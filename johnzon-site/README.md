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
build when moving or removing files to clear old pages from the output directory.

The module is part of the default reactor. Maven skips install and deploy
for the website artifact. The existing Maven Site and SVN publishing flow
remains in place while the community evaluates this prototype.

## Where to edit

* Write pages in AsciiDoc under `src/main/site/content/`.
  For example, `docs/core.adoc` becomes `/docs/core/`. Give headings stable
  IDs for bookmarks. Use `link:{root}/docs/core/[Core]` for site links.
* Edit the homepage and shared FreeMarker templates in `src/main/site/templates/`.
  CSS, JavaScript, the logo and fonts live under `src/main/site/assets/`.

Maven runs `SiteGenerator` once at package time. It reads the AsciidoctorJ
section tree for navigation and search, then renders each page with FreeMarker.
`ReferenceGenerator` uses the reactor's JSON-B implementation for the four
homepage examples and checks the Mapper converters in both directions. Add
a fixture to `sampleValues()` for each new converter. The Mapper guide places
the table at `// generated converters`.

The reports page links to the existing Maven reports on johnzon.apache.org.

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
See the license files in `src/main/site/assets/fonts/`. The `assets/js/`
directory contains PrismJS 1.30.0 and its MIT license. To update the bundle,
concatenate the minified core, markup, clike, java, json and kotlin components
in that order and update the version header and license.
