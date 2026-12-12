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
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import java.util.TreeSet;
import java.util.UUID;

import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.config.PropertyNamingStrategy;
import jakarta.json.bind.config.PropertyOrderStrategy;

import org.apache.johnzon.mapper.Adapter;
import org.apache.johnzon.mapper.internal.AdapterKey;
import org.apache.johnzon.mapper.map.LazyConverterMap;

public final class GenerateReference {
    private GenerateReference() {
        // Maven entry point
    }

    public static void main(final String[] args) throws Exception {
        final Path input = Path.of(args[0]);
        final Path module = Path.of(args[3]);
        final StringBuilder config = new StringBuilder(Files.readString(module.resolve("src/main/jbake/jbake.properties")));
        Releases.detect(input.getParent()).forEach((key, value) -> config.append(key).append('=').append(value).append('\n'));
        Files.writeString(input.resolve("jbake.properties"), config);
        converters(input.resolve("content/docs/mapper/converters.inc"), args[1]);
        examples(input.resolve("templates"));
        prism(input.resolve("assets/js"), args[2]);
    }

    private static void converters(final Path file, final String version) throws IOException {
        final LazyConverterMap registry = new LazyConverterMap();
        final Map<Class<?>, Object> samples = sampleValues();
        final TreeSet<AdapterKey> keys = new TreeSet<>(Comparator.comparing(key -> key.getFrom().getTypeName()));
        keys.addAll(registry.adapterKeys());
        // Also probe the fixtures: LocalTime and UUID resolve lazily but are not initially enumerated.
        samples.keySet().forEach(type -> keys.add(new AdapterKey(type, String.class)));

        final StringBuilder rows = new StringBuilder("Generated from `johnzon-mapper` " + version + ".\n\n"
                + "[cols=\"1,1\",options=\"header\"]\n|===\n|Java type |Example string\n");
        for (final AdapterKey key : keys) {
            final Adapter<?, ?> adapter = registry.get(key);
            if (adapter == null) {
                continue; // e.g. optional big-number adapters when disabled
            }
            final Object sample = samples.get(key.getFrom());
            rows.append("|`").append(key.getFrom().getTypeName()).append("` |")
                    .append(sample == null ? "—" : "`" + convert(adapter, sample) + "`").append('\n');
        }
        Files.writeString(file, rows.append("|===\n"));
    }

    @SuppressWarnings("unchecked")
    private static String convert(final Adapter<?, ?> adapter, final Object sample) {
        final Adapter<Object, String> converter = (Adapter<Object, String>) adapter;
        final String value = converter.from(sample);
        if (!value.equals(converter.from(converter.to(value)))) {
            throw new IllegalStateException("Example does not round-trip for " + sample.getClass());
        }
        return value;
    }

    private static Map<Class<?>, Object> sampleValues() throws IOException {
        final ZonedDateTime time = ZonedDateTime.parse("1965-08-01T10:15:30Z");
        final URI uri = URI.create("https://johnzon.apache.org/");
        final Map<Class<?>, Object> samples = new LinkedHashMap<>();
        samples.put(String.class, "Dune");
        samples.put(BigDecimal.class, new BigDecimal("14.95"));
        samples.put(BigInteger.class, BigInteger.valueOf(1965));
        samples.put(URI.class, uri);
        samples.put(URL.class, uri.toURL());
        samples.put(Duration.class, Duration.ofMinutes(90));
        samples.put(Instant.class, time.toInstant());
        samples.put(LocalDate.class, time.toLocalDate());
        samples.put(LocalDateTime.class, time.toLocalDateTime());
        samples.put(LocalTime.class, time.toLocalTime());
        samples.put(OffsetDateTime.class, time.toOffsetDateTime());
        samples.put(OffsetTime.class, time.toOffsetDateTime().toOffsetTime());
        samples.put(Period.class, Period.ofMonths(6));
        samples.put(ZoneId.class, ZoneId.of("Europe/Paris"));
        samples.put(ZoneOffset.class, ZoneOffset.ofHours(2));
        samples.put(ZonedDateTime.class, time.withZoneSameInstant(ZoneId.of("Europe/Paris")));
        samples.put(Calendar.class, GregorianCalendar.from(time));
        samples.put(Date.class, Date.from(time.toInstant()));
        samples.put(GregorianCalendar.class, GregorianCalendar.from(time));
        samples.put(Locale.class, Locale.US);
        samples.put(SimpleTimeZone.class, new SimpleTimeZone(0, "UTC"));
        samples.put(TimeZone.class, TimeZone.getTimeZone("Europe/Paris"));
        samples.put(UUID.class, UUID.fromString("cdc80494-3241-4fc7-8f20-d46d72916ea8"));
        return samples;
    }

    private static void examples(final Path templates) throws Exception {
        for (final boolean snake : new boolean[]{true, false}) {
            for (final boolean nulls : new boolean[]{false, true}) {
                final JsonbConfig config = new JsonbConfig()
                        .withFormatting(true)
                        .withPropertyOrderStrategy(PropertyOrderStrategy.LEXICOGRAPHICAL)
                        .withNullValues(nulls)
                        .withPropertyNamingStrategy(snake ? PropertyNamingStrategy.LOWER_CASE_WITH_UNDERSCORES : PropertyNamingStrategy.IDENTITY);
                try (var jsonb = JsonbBuilder.create(config)) {
                    Files.writeString(templates.resolve("book-" + snake + "-" + nulls + ".json"), jsonb.toJson(new Book()));
                }
            }
        }
    }

    public static class Book {
        public String author = "Frank Herbert";
        public int releaseYear = 1965;
        public String subtitle = null;
        public String title = "Dune";
    }

    private static void prism(final Path js, final String version) throws IOException {
        final String base = "/META-INF/resources/webjars/prismjs/" + version + "/";
        try (OutputStream out = Files.newOutputStream(js.resolve("prism.js"))) {
            for (final String language : List.of("core", "markup", "clike", "java", "json", "kotlin")) {
                copy(base + "components/prism-" + language + ".min.js", out);
                out.write('\n');
            }
        }
        try (OutputStream out = Files.newOutputStream(js.resolve("prism-LICENSE.txt"))) {
            copy(base + "LICENSE", out);
        }
    }

    private static void copy(final String resource, final OutputStream out) throws IOException {
        try (InputStream in = GenerateReference.class.getResourceAsStream(resource)) {
            Objects.requireNonNull(in, resource).transferTo(out);
        }
    }
}
