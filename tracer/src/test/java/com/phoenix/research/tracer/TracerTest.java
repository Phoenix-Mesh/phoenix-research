// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.phoenix.research.tracer.sample.Shop;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Traces {@link Shop} in its own JVM and reads the CSV. */
class TracerTest {

    @TempDir
    Path folder;

    @Test
    void recordsTheRelationsOfAStrategy() throws Exception {
        List<String> trace = trace();

        // the layout of a trace exported by JIVE: no header, all quoted
        assertEquals("\"main\", \"1\", \"SYSTEM\", \"Type Load\", \"class=Shop\"", trace.get(0));
        assertTrue(trace.stream().anyMatch(row -> row.matches(
                "\"main\", \"\\d+\", \"Shop\\.java:\\d+\", \"Method Entered\", \"\"")));
        // creation, containment and invocation
        assertContains(trace, "\"New Object\", \"object=Shop$Half:1\"");
        assertContains(trace, "\"Field Write\", \"context=Shop:1, discount=Shop$Half:1\"");
        assertContains(trace,
                "\"Method Call\", \"caller=Shop:1#sell:1, target=Shop$Half:1#apply:1\"");
        assertContains(trace, "\"Variable Write\", \"context=Shop$Half:1#apply:1, price=10\"");
    }

    @Test
    void recordsStaticFieldsWithTheClassAsContainer() throws Exception {
        assertContains(trace(), "\"Field Write\", \"context=Shop, current=Shop:1\"");
    }

    @Test
    void closesMethodsThatThrow() throws Exception {
        List<String> trace = trace();

        assertContains(trace,
                "\"Method Exit\", \"returner=Shop$Broken:1#apply:1, value=<exception>\"");
        assertEquals(count(trace, "\"Method Call\""), count(trace, "\"Method Exit\""));
    }

    /** The JVM refuses to read the parameters the compiler adds; Core has both kinds. */
    @Test
    void leavesOutHiddenConstructorParameters() throws Exception {
        List<String> trace = trace();

        assertContains(trace, "\"New Object\", \"object=Shop$1:1\"");
        assertContains(trace, "\"Variable Write\", \"context=Shop$1:1#apply:1, price=20\"");
        assertContains(trace, "\"Variable Write\", \"context=Shop$Season:1#Shop$Season:1, percent=30\"");
    }

    /** Entry and return of an empty method are the same instruction. */
    @Test
    void closesEmptyMethodsAtOnce() throws Exception {
        assertContains(trace(), "\"Method Exit\", \"returner=Shop#nothing:1, value=<void>\"");
    }

    @Test
    void numbersEventsWithoutGaps() throws Exception {
        List<String> trace = trace();
        for (int i = 0; i < trace.size(); i++) {
            assertEquals(" \"" + (i + 1) + '"', trace.get(i).split(",")[1]);
        }
    }

    private List<String> trace() throws Exception {
        int port;
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        Path file = folder.resolve("trace.csv");
        Process shop = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,quiet=y,address=127.0.0.1:" + port,
                "-cp", System.getProperty("java.class.path"), Shop.class.getName())
                .inheritIO().start();
        try {
            Main.main(new String[] {"--attach", "127.0.0.1:" + port, "--out", file.toString(),
                "--package", "com.phoenix.research.tracer.sample."});
            assertEquals(0, shop.waitFor());
        } finally {
            shop.destroyForcibly();
        }
        return Files.readAllLines(file);
    }

    private static void assertContains(List<String> trace, String end) {
        assertTrue(trace.stream().anyMatch(row -> row.endsWith(end)), () -> "no row ends with " + end);
    }

    private static long count(List<String> trace, String part) {
        return trace.stream().filter(row -> row.contains(part)).count();
    }
}
