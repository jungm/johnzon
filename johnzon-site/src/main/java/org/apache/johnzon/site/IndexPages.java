/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.johnzon.site;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/** Give Markdown and AsciiDoc the same section navigation, search and code controls. */
public final class IndexPages {
    private IndexPages() {
        // Maven entry point
    }

    public static void main(final String[] args) throws IOException {
        final Path site = Path.of(args[0]);
        final String prefix = args[1].replaceFirst("/+$", "");
        if (!prefix.isEmpty() && !prefix.matches("(/[A-Za-z0-9._-]+)+")) {
            throw new IllegalArgumentException("Expected a site path such as /johnzon-site-proposal/");
        }
        final JsonArrayBuilder index = Json.createArrayBuilder();
        try (Stream<Path> paths = Files.walk(site)) {
            for (final Path path : paths.filter(p -> p.toString().endsWith(".html")).sorted().collect(Collectors.toList())) {
                final Document page = Jsoup.parse(Files.readString(path));
                page.outputSettings().prettyPrint(false);
                final Element article = page.selectFirst("article");
                final String url = prefix + "/" + site.relativize(path).toString().replace('\\', '/').replaceFirst("index\\.html$", "");
                if (article != null && !url.endsWith("/404.html")) {
                    sections(article, index, url);
                    decorate(page);
                }
                page.select("a[href=/apidocs/index.html]").attr("href", args[2]);
                for (final String attribute : List.of("href", "src", "data-index")) {
                    for (final Element element : page.select("[" + attribute + "^=/]")) {
                        element.attr(attribute, prefix + element.attr(attribute));
                    }
                }
                Files.writeString(path, page.outerHtml());
            }
        }
        final JsonArray entries = index.build();
        Files.writeString(site.resolve("search.json"), entries.toString());
        // Compare guide coverage independently of the deployment path and rendering order.
        Files.write(site.resolveSibling("sections.tsv"), entries.getValuesAs(JsonObject.class).stream()
                .map(entry -> entry.getString("url").substring(prefix.length()) + "\t" + entry.getString("title"))
                .sorted().collect(Collectors.toList()));
    }

    private static void sections(final Element article, final JsonArrayBuilder index, final String url) {
        final String title = article.selectFirst("h1").text();
        final Element toc = new Element("ul");
        Element group = toc;
        String heading = title;
        String anchor = "";
        final StringBuilder text = new StringBuilder();
        for (final Element block : article.select("h2, h3, h4, p, pre, li, tr")) {
            if (!block.tagName().matches("h[234]")) {
                if (block.parent().closest("li, tr") == null) {
                    text.append(block.text()).append(' ');
                }
                continue;
            }

            addEntry(index, heading, url + anchor, text);
            if (block.id().isEmpty()) {
                block.attr("id", block.text().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 -]", "").replace(' ', '-'));
            }
            heading = title + " · " + block.text();
            anchor = "#" + block.id();
            text.setLength(0);
            if (block.is("h2")) {
                group = toc;
            } else if (group == toc && !toc.children().isEmpty()) {
                group = toc.lastElementChild().appendElement("ul");
            }
            group.appendElement("li").appendElement("a").attr("href", anchor).text(block.text());
        }
        addEntry(index, heading, url + anchor, text);
        article.ownerDocument().select(".toc-links").forEach(nav -> nav.appendChild(toc.clone()));
    }

    private static void addEntry(final JsonArrayBuilder index, final String heading, final String url, final StringBuilder text) {
        index.add(Json.createObjectBuilder().add("title", heading).add("text", text.toString().trim()).add("url", url));
    }

    private static void decorate(final Document page) {
        page.select("article table").stream().filter(table -> !table.parent().hasClass("table-wrap"))
                .forEach(table -> table.wrap("<div class=\"table-wrap\"></div>"));
        for (final Element code : page.select("article pre > code")) {
            if (code.closest(".examples") != null) {
                continue;
            }
            final Element pre = code.parent();
            pre.wrap("<div class=\"codebox\"></div>");
            final Element heading = pre.parent().prependElement("div").addClass("code-head");
            heading.appendElement("span").text(code.className().replace("language-", "").toUpperCase(Locale.ROOT));
            heading.appendChild(page.selectFirst("template#copy-control button").clone());
        }
    }
}
