title=Download
description=Download Apache Johnzon binaries and source archives, checksums and signatures.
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

For Maven or Gradle, [copy the dependencies](/docs/#add-johnzon-to-your-build)
for your project. All modules use the group ID `org.apache.johnzon` on
[Maven Central](https://repo.maven.apache.org/maven2/org/apache/johnzon/).

## Johnzon 2.x

Use this release for `jakarta.json` and `jakarta.json.bind` imports. It implements
JSON-P 2.1 and JSON-B 3.0 for Jakarta EE 10 and later.

<!-- current -->

## Johnzon 1.3.x

Use the maintenance release for Java EE 8 applications that import `javax.json`
or `javax.json.bind`. It implements JSON-P 1.1 and JSON-B 1.0.

<!-- legacy -->

<details class="toc">
<summary>Java EE 8 API dependencies</summary>

```xml
<dependency>
  <groupId>org.apache.geronimo.specs</groupId>
  <artifactId>geronimo-json_1.1_spec</artifactId>
  <version>1.0</version>
</dependency>
<dependency>
  <groupId>org.apache.geronimo.specs</groupId>
  <artifactId>geronimo-jsonb_1.0_spec</artifactId>
  <version>1.2</version>
</dependency>
```

</details>

## Verifying releases

Compare the archive’s SHA-512 checksum with the published value. Verify its
PGP signature with the [Johnzon release keys](https://downloads.apache.org/johnzon/KEYS).
The [Apache verification guide](https://www.apache.org/info/verification.html)
explains how to check the signing key and signature.

## Older releases

The [Apache archives](https://archive.apache.org/dist/johnzon/) contain previous releases.
For Jakarta EE 9, use the `jakarta` classifier on the 1.2.x artifacts.
Johnzon 1.0.x targets Java EE 7 and has reached end of life.
