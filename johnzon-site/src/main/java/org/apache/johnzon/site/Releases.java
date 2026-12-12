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
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

public final class Releases {
    private static final String DOWNLOADS = "https://downloads.apache.org/johnzon/";

    private Releases() {
        // Utility class
    }

    // CI resolves the pair once so the website and the release Javadoc use the same version.
    public static void main(final String[] args) throws IOException {
        System.out.println(published());
    }

    static Map<String, String> detect() throws IOException {
        final String selected = System.getenv("JOHNZON_RELEASES");
        final String versions = selected == null ? published() : selected;
        if (!versions.matches("2\\.\\d+\\.\\d+ 1\\.\\d+\\.\\d+")) {
            throw new IllegalArgumentException("Expected a published 2.x and 1.x version in JOHNZON_RELEASES");
        }
        final String[] pair = versions.split(" ");
        return Map.of("release", pair[0], "legacy", pair[1]);
    }

    private static String published() throws IOException {
        final String index = listing("");
        final String current = latest(index, 2);
        final String legacy = latest(index, 1);
        for (final String version : List.of(current, legacy)) {
            final String files = listing("johnzon-" + version + "/");
            for (final String name : List.of("apache-johnzon-" + version + "-bin.zip", "johnzon-" + version + "-source-release.zip")) {
                for (final String suffix : List.of("", ".asc", ".sha512")) {
                    if (!files.contains("href=\"" + name + suffix + "\"")) {
                        throw new IOException("Missing Apache download: " + name + suffix);
                    }
                }
            }
        }
        return current + " " + legacy;
    }

    static String latest(final String index, final int major) {
        return Pattern.compile("href=\"johnzon-(" + major + "\\.(\\d+)\\.(\\d+))/\"").matcher(index).results()
                .max(Comparator.comparingInt((MatchResult match) -> Integer.parseInt(match.group(2)))
                        .thenComparingInt(match -> Integer.parseInt(match.group(3))))
                .orElseThrow(() -> new IllegalStateException("No published Johnzon " + major + ".x release")).group(1);
    }

    private static String listing(final String path) throws IOException {
        final URLConnection connection = URI.create(DOWNLOADS + path).toURL().openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(30000);
        try (InputStream input = connection.getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
