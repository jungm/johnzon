title=Core (JSON-P)
description=Parse and generate JSON streams, build trees and apply patches.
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

Use `JsonReader` and `JsonWriter` to work with a complete JSON object or array.
For documents too large to keep in memory, use `JsonParser` and `JsonGenerator`
to process one event at a time. Both APIs are part of JSON-P 2.1.

Add [Johnzon Core and the JSON-P API](/docs/#add-johnzon-to-your-build) to your build.
This example reads the title without building a tree.

```java
var input = new StringReader("{\"title\":\"Dune\"}");
try (var parser = Json.createParser(input)) {
    while (parser.hasNext()) {
        if (parser.next() == JsonParser.Event.KEY_NAME
                && "title".equals(parser.getString())
                && parser.next() == JsonParser.Event.VALUE_STRING) {
            System.out.println(parser.getString());
        }
    }
}
```

## Factory configuration

### JsonGeneratorFactory

Pass a configuration map to `Json.createGeneratorFactory`. Reuse the factory
for generators that share the same settings.

```java
var factory = Json.createGeneratorFactory(Map.of(
    JsonGenerator.PRETTY_PRINTING, true,
    "org.apache.johnzon.default-char-buffer-generator", 8192
));
```

| Property | Type | Effect |
|----------|------|--------|
| `org.apache.johnzon.encoding` | String or Charset | Character encoding for output streams. Defaults to UTF-8. |
| `org.apache.johnzon.buffer-strategy` | String | Reuse buffers from a pool (`QUEUE`, the default), keep one per thread (`THREAD_LOCAL`), allocate per call (`BY_INSTANCE`), or share one buffer (`SINGLETON`). |
| `org.apache.johnzon.default-char-buffer-generator` | int | Generator buffer length in characters. Must be positive. Defaults to 65,536. |
| `org.apache.johnzon.boundedoutputstreamwriter` | int | A positive value sets the buffer size for Johnzon’s bounded writer. Otherwise the generator uses `OutputStreamWriter`. |

## JSON Pointer and `/-`

Use `/-` to append an element to an array. To read, replace or remove the last
element, give its numeric index.

```java
var titles = Json.createArrayBuilder().add("Dune").build();
var updated = Json.createPointer("/-").add(titles, Json.createValue("Solaris"));
// ["Dune","Solaris"]
```

Johnzon 1.x also accepted `/-` for operations on the last element unless you
installed `johnzon-jsonp-strict`. Since 2.0, Core enforces the JSON-P rules
and the separate strict module is no longer available.
