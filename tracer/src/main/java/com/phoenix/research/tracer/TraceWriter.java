// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/**
 * Writes events as JIVE exports them: no header, and rows of the form
 * {@code "thread", "id", "File.java:line", "type", "info"}. This class alone
 * knows the file format. A name ending in {@code .gz} is compressed.
 */
final class TraceWriter implements AutoCloseable {

    enum Type {
        TYPE_LOAD("Type Load"),
        NEW_OBJECT("New Object"),
        METHOD_CALL("Method Call"),
        METHOD_ENTERED("Method Entered"),
        METHOD_EXIT("Method Exit"),
        METHOD_RETURNED("Method Returned"),
        VARIABLE_WRITE("Variable Write"),
        FIELD_WRITE("Field Write");

        final String label;

        Type(String label) {
            this.label = label;
        }
    }

    private final Writer out;
    private final Map<Type, Long> counts = new EnumMap<>(Type.class);
    private long id;

    TraceWriter(Path file) throws IOException {
        OutputStream stream = Files.newOutputStream(file);
        if (file.toString().endsWith(".gz")) {
            stream = new GZIPOutputStream(stream);
        }
        out = new BufferedWriter(new OutputStreamWriter(stream, StandardCharsets.UTF_8));
    }

    void write(String thread, String source, int line, Type type, String info) throws IOException {
        out.write(String.join(", ", quote(thread), quote(Long.toString(++id)),
                quote(line > 0 ? source + ':' + line : source), quote(type.label), quote(info)) + '\n');
        counts.merge(type, 1L, Long::sum);
    }

    long total() {
        return id;
    }

    Map<Type, Long> counts() {
        return counts;
    }

    static String quote(String text) {
        return '"' + text.replace("\"", "\"\"").replace("\r", "\\r").replace("\n", "\\n") + '"';
    }

    @Override
    public void close() throws IOException {
        out.close();
    }
}
