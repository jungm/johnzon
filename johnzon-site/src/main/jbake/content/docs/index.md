title=Getting started
description=Add Johnzon with Maven or Gradle and run your first Java example.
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

Apache Johnzon is a top-level project of the Apache Software Foundation.
It implements [Jakarta JSON Processing 2.1](https://jakarta.ee/specifications/jsonp/2.1/)
and [Jakarta JSON Binding 3.0](https://jakarta.ee/specifications/jsonb/3.0/).
The project also provides an object mapper and integrations for JAX-RS and WebSocket.

Use Johnzon 2.x with Java 11 or later and the `jakarta.*` APIs. For projects that still import `javax.json`, see [Choosing a version](#choosing-a-version).

## Add Johnzon to your build

For a standalone application, paste the Maven entries inside `<dependencies>` in
`pom.xml`, or add the Gradle block to your build file. Both examples use
[Maven Central](https://repo.maven.apache.org/maven2/org/apache/johnzon/).

<!-- setup -->

Save the Java example as `Example.java` in your source directory and run its
`main` method. The JSON-B example writes a book as JSON. The JSON-P example
reads the title from a JSON object.

## The API jars

[JSON-B](/docs/jsonb/) brings in [Mapper](/docs/mapper/) and [Core](/docs/core/).
The two Jakarta API jars supply the interfaces. If you only need JSON-P, use
`johnzon-core` with `jakarta.json-api`.

On a Jakarta EE server, check which APIs and providers the server includes.
For APIs the server supplies, use Maven scope `provided` or Gradle
`compileOnly`. If the server already supplies Johnzon, omit the corresponding
implementation jars from the deployment.

If Java loads a different JSON-P provider, check that `ServiceLoader` can see
`johnzon-core`. The [Jakarta JSON-P API](https://github.com/jakartaee/jsonp-api/blob/2.1.2/api/src/main/java/jakarta/json/spi/JsonProvider.java#L74-L79)
falls back to Parsson when it cannot find a provider.

## Choosing a version

<!-- versions -->

See [Download](/download/) for release archives and signatures.

## API reference

The [Javadoc](/apidocs/index.html) lists classes and methods by package.
For server configuration, see [JAX-RS](/docs/jaxrs/) and [WebSocket](/docs/websocket/).
