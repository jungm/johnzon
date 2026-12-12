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
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;

final class Releases {
    private Releases() {
        // Utility class
    }

    static Map<String, String> detect(final Path module, final String reactor) throws InterruptedException {
        final String published = System.getenv("JOHNZON_RELEASES");
        if (published != null) {
            if (!published.matches("2\\.\\d+\\.\\d+ 1\\.\\d+\\.\\d+")) {
                throw new IllegalArgumentException("Expected JOHNZON_RELEASES to contain a 2.x and a 1.x version");
            }
            return versions(published, reactor);
        }
        // Local previews never need network access. Source archives and shallow clones may have no tags.
        String tags = "";
        try {
            final Process git = new ProcessBuilder("git", "tag", "--sort=-version:refname", "--list", "v[12].*")
                    .directory(module.toFile()).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            final String output = new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (git.waitFor() == 0) {
                tags = output;
            }
        } catch (final IOException unavailable) {
            // Git is optional when building the source distribution.
        }
        return versions(tags, reactor);
    }

    // Both git tag and the publishing script supply stable versions in descending version order.
    static Map<String, String> versions(final String candidates, final String reactor) {
        String current = "";
        String legacy = "";
        for (final String token : candidates.split("\\s+")) {
            final String version = token.replaceFirst("^v", "");
            if (current.isEmpty() && version.matches("2\\.\\d+\\.\\d+")) {
                current = version;
            } else if (legacy.isEmpty() && version.matches("1\\.\\d+\\.\\d+")) {
                legacy = version;
            }
        }
        return Map.of("current", current, "legacy", legacy, "release", current.isEmpty() ? reactor : current);
    }
}
