title=Extras
description=Validate JSON against a schema, evaluate JSON Logic and configure OSGi.
type=page
status=published
~~~~~~
<!--
  Licensed to the Apache Software Foundation (ASF) under one
  or more contributor license agreements.  See the NOTICE file
  distributed with this work for additional information
  regarding copyright ownership.  The ASF licenses this file
  to you under the Apache License, Version 2.0 (the
  "License"); you may not use this file except in compliance
  with the License.  You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing,
  software distributed under the License is distributed on an
  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
  KIND, either express or implied.  See the License for the
  specific language governing permissions and limitations
  under the License.
-->

The following modules are available separately from Maven Central.

## JSON Schema

```xml
<dependency>
  <groupId>org.apache.johnzon</groupId>
  <artifactId>johnzon-jsonschema</artifactId>
  <version>${johnzon.version}</version>
</dependency>
```

Create a validator from a [JSON Schema](https://json-schema.org/) and reuse
it for documents that follow the same schema.

```java
var schema = Json.createObjectBuilder().add("type", "object").build();
try (var factory = new JsonSchemaValidatorFactory();
     var validator = factory.newInstance(schema)) {
    ValidationResult result = validator.apply(JsonValue.EMPTY_JSON_ARRAY);
    System.out.println(result.getErrors());
}
```

This validator does not support schema references,
`dependencies`, `propertyNames`, `if`/`then`/`else`, `allOf`/`anyOf`/`oneOf`/`not`, or
`format` validations.

## JSON Logic

```xml
<dependency>
  <groupId>org.apache.johnzon</groupId>
  <artifactId>johnzon-jsonlogic</artifactId>
  <version>${johnzon.version}</version>
</dependency>
<dependency> <!-- requires an implementation of JSON-P -->
  <groupId>org.apache.johnzon</groupId>
  <artifactId>johnzon-core</artifactId>
  <version>${johnzon.version}</version>
</dependency>
```

Pass a [JSON Logic](https://jsonlogic.com/) expression and its input to
`JohnzonJsonLogic.apply`. This example adds two numbers.

```java
var logic = new JohnzonJsonLogic();
var expression = Json.createObjectBuilder()
        .add("+", Json.createArrayBuilder().add(2).add(3))
        .build();
JsonValue result = logic.apply(expression, JsonValue.EMPTY_JSON_ARRAY);
```

Johnzon adds `jsonpatch`, `jsonmergediff` and `jsonmergepatch` to the standard
operators. Register `log` yourself so it uses your application’s logger.

```java
logic.registerOperator("log", (engine, config, params) -> {
    var value = engine.apply(config, params);
    log.info(value.toString());
    return value;
});
```

## JSON-B Extras

```xml
<dependency>
  <groupId>org.apache.johnzon</groupId>
  <artifactId>johnzon-jsonb-extras</artifactId>
  <version>${johnzon.version}</version>
</dependency>
```

Use standard [JSON-B 3.0](/docs/jsonb/) polymorphism for new applications.
If you need to preserve the JSON format used by Johnzon’s earlier extension,
list the allowed subclasses on the root class.

```java
@Polymorphic.JsonChildren({
        Child1.class,
        Child2.class
})
public abstract class Root {
    public String name;
}
```

Give each subclass an ID. The default is its simple class name.

```java
@Polymorphic.JsonId("first")
public class Child1 extends Root {
    public String type;
}
```

Annotate each field that uses the root type, including collections.

```java
public class Wrapper {
    @JsonbTypeSerializer(Polymorphic.Serializer.class)
    @JsonbTypeDeserializer(Polymorphic.DeSerializer.class)
    public Root root;

    @JsonbTypeSerializer(Polymorphic.Serializer.class)
    @JsonbTypeDeserializer(Polymorphic.DeSerializer.class)
    public List<Root> roots;
}
```

Register these serializers and deserializers through annotations.
`JsonbConfig.withSerializers` and `withDeserializers` do not support this extension.

## OSGi JAX-RS Whiteboard

Use `johnzon-osgi` to register JSON-B readers and writers with
[OSGi JAX-RS Whiteboard](https://osgi.org/specification/osgi.cmpn/7.0.0/service.jaxrs.html)
applications. They handle `application/json` by default. Configure them in
Configuration Admin under PID `org.apache.johnzon.jaxrs.jsonb`.

| Property | Effect | Type | Default |
|----------|----------|------|---------|
| `ignores` | Fully qualified class names to ignore | String[] | empty |
| `osgi.jaxrs.application.select` | Select applications unless they set `johnzon.jsonb=false` | String | `(!(johnzon.jsonb=false))` |
| `osgi.jaxrs.media.type` | Media types handled | String[] | `application/json` |
| `throw.no.content.exception.on.empty.streams` | Throw `NoContentException` for empty input | boolean | `false` |
| `fail.on.unknown.properties` | Reject unknown JSON properties | boolean | `false` |
| `use.js.range` | Use JavaScript’s safe integer range | boolean | `false` |
| `other.properties` | Additional Java properties | String | empty |
| `ijson` | Enable strict I-JSON handling | boolean | `false` |
| `encoding` | Character encoding | String | empty |
| `binary.datastrategy` | Binary data encoding strategy | String | empty |
| `property.naming.strategy` | Map Java property names to JSON keys | String | empty |
| `property.order.strategy` | Set the output order of properties | String | empty |
| `null.values` | Include null values | boolean | `false` |
| `pretty` | Indent JSON output | boolean | `false` |
| `fail.on.missing.creator.values` | Reject missing creator arguments | boolean | `false` |
| `polymorphic.serialization.predicate` | Classes for polymorphic serialization | String | empty |
| `polymorphic.deserialization.predicate` | Classes for polymorphic deserialization | String | empty |
| `polymorphic.discriminator` | JSON property that identifies the type | String | empty |

For [OSGi CDI Integration](https://osgi.org/specification/osgi.enterprise/7.0.0/service.cdi.html),
the module registers a `jakarta.enterprise.inject.spi.Extension` service with
`osgi.cdi.extension=JavaJSONB`. Apache Aries CDI loads this extension automatically
because it declares `aries.cdi.extension.mode=implicit`.
