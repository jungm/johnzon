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
remains available until the first production cutover.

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

The build reads [Apache downloads](https://downloads.apache.org/johnzon/)
and selects the highest stable 2.x and 1.x versions. It checks for both
archives, checksums and signatures. Missing or incomplete listings fail the
build. `Releases` writes both versions and the Git tag for Javadoc to
`target/releases.properties`. To compare two builds with the same releases,
set `JOHNZON_RELEASE_FILE` to the absolute path of the first build’s file.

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
`SiteAssembly` copies the repository’s `.asf.yaml` to the root of each website
branch. The `whoami` settings restrict publication to the matching branches.
The static files go in `output/`.
Only the jobs updating those branches have write access. They use the built-in
GitHub token. The branch rules must permit these updates.

Before the first production run, confirm the SVN revision in the staging
workflow still covers the reports and archives to retain. The first
[ASF Git publication](https://github.com/apache/infrastructure-asfyaml#publishing-a-branch-to-your-project-web-site)
replaces the SVN subscription. Coordinate the cutover with the project and
stop using `siteDeploy.sh` for this site.

## Preview deployments

Set `-Dsite.path=/johnzon-site-proposal/` for a deployment below that path.
Javadoc links default to the published API reference. For a self-contained
preview, build with `-Dsite.javadoc=/apidocs/index.html`. Run the following
from the repository root after building the release aggregate.

```sh
java -cp johnzon-site/target/classes org.apache.johnzon.site.SiteAssembly /path/to/release/target
```

This creates `johnzon-site/target/website/`. Passing the exported SVN snapshot
directory as a second argument creates the ASF layout instead. Start with a
clean Maven build before assembling again.

## Third-party assets

DM Sans and Open Sans are distributed under the SIL Open Font License.
See the license files in `src/main/site/assets/fonts/`. The `assets/js/`
directory contains PrismJS 1.30.0 and its MIT license. To update the bundle,
concatenate the minified core, markup, clike, java, json and kotlin components
in that order and update the version header and license.
