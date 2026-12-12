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
remains available until the first production cutover.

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

The build reads [Apache downloads](https://downloads.apache.org/johnzon/)
and selects the highest stable 2.x and 1.x versions. It checks for both
archives, checksums and signatures. Missing or incomplete listings fail the
build. CI runs `johnzon-site/releases.sh` once and shares that pair through
`JOHNZON_RELEASES` so the dependency examples and Javadoc stay in sync.

## Publishing on Apache infrastructure

1. **Stage website** runs on pushes to `apache/johnzon`'s `master` branch.
   Run it manually on `master` to pick up a release without a source change.
   The build takes the site from `master` and Javadoc from the published 2.x
   tag. A separate job pushes the result to `asf-staging`.
2. Review [the staging site](https://johnzon.staged.apache.org/). Copy the
   full staging commit SHA from the workflow summary.
3. Run **Publish website** on `master` with that SHA. It verifies the staged
   commit and fast-forwards `asf-site` to it. If staging has changed, review
   the new version before publishing.

Both workflows skip forks. Pull requests run the existing Maven checks.
The website branches contain `.asf.yaml` and the static files in `output/`.
Only the jobs updating those branches have write access. They use the built-in
GitHub token. The branch rules must permit these updates.

Before the first production run, confirm the SVN revision in the staging
workflow still covers the reports and archives to retain. The first
[ASF Git publication](https://github.com/apache/infrastructure-asfyaml#publishing-a-branch-to-your-project-web-site)
replaces the SVN subscription. Coordinate the cutover with the project and
stop using `siteDeploy.sh` for this site.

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
