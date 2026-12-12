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
# Johnzon website proof of concept

From the repository root, use Maven with JDK 17 or 21.

```sh
mvn -pl johnzon-site -am -DskipTests clean package
```

Open `johnzon-site/target/site/` through a static HTTP server. For example,
`python3 -m http.server 8080 --bind 127.0.0.1 --directory johnzon-site/target/site`
serves the site at <http://127.0.0.1:8080/>. Rebuild after edits. Use a clean
build when moving or removing files to clear old pages from the staging directory.

The module is part of the default reactor. Maven skips install and deploy
for the website artifact. The existing Maven Site and SVN publishing flow
remains in place while the community evaluates this prototype.

## Where to edit

* `src/main/jbake/content/docs/mapper/index.adoc` is the AsciiDoc guide.
  The other guides still use Markdown. Each guide lives in a directory
  with an index file so links work with directory URLs.
* `src/main/jbake/templates/` contains the FreeMarker layouts, homepage,
  examples and navigation. `assets/` holds local CSS, JavaScript and fonts.
* `GenerateReference` runs before JBake. It renders all four JSON-B outputs
  and generates the Mapper guide's converter table from the local reactor.
  The table checks both conversion directions with fixed sample values.
  When adding an adapter, give it a sample in `sampleValues()`.
* `IndexPages` builds the heading links and search index from rendered HTML.
  Search for `java.util.UUID` and follow the result to the converter table.

Generated inputs and HTML live under `target/`. The build needs neither
a running service nor a separate frontend installation.

## Release versions

A local build uses the highest stable `v2.x.y` and `v1.x.y` tags available in
the checkout. With no tags, examples use the reactor version and downloads
link to Apache's directory. Maven makes no network requests for release discovery.

For publication, resolve both lines once from the Apache distribution directory.
The script checks that the binary and source archives, checksums and signatures
are listed. It fails if either line is missing or incomplete.

```sh
export JOHNZON_RELEASES
JOHNZON_RELEASES=$(./johnzon-site/releases.sh) || exit 1
mvn -pl johnzon-site -am -DskipTests clean package
```

The first version in `JOHNZON_RELEASES` is the current 2.x release. Use its
`v` tag for aggregate Javadoc. The second version is the 1.x maintenance release.

## Preview deployments

Set `-Dsite.path=/johnzon-site-proposal/` for a deployment below that path.
Javadoc links default to the published API reference. To include a separately
built release aggregate, set `-Dsite.javadoc=/apidocs/index.html` and copy the
aggregate to `johnzon-site/target/site/apidocs/` after the build.
Publish just the contents of `johnzon-site/target/site/`.

## Third-party assets

DM Sans and Open Sans are distributed under the SIL Open Font License.
See the license files in `src/main/jbake/assets/fonts/`. The build copies
the selected PrismJS grammars and their MIT license from the WebJar into
`target/site/js/`.
