// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer;

import com.sun.jdi.Bootstrap;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.AttachingConnector;
import com.sun.jdi.connect.Connector;
import java.net.ConnectException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Attaches to a JVM waiting for a debugger and writes its trace. */
public final class Main {

    private static final String USAGE = """
            usage: tracer --out FILE [--attach HOST:PORT] [--package PREFIX] [--exclude PATTERN]...

              --out FILE          CSV trace to write; FILE.gz is compressed
              --attach HOST:PORT  debug port of the JVM (default 127.0.0.1:5005)
              --package PREFIX    trace classes whose name starts with it (default com.phoenix.)
              --exclude PATTERN   leave out a class or, with a final *, a package; repeatable

            Start the JVM to trace with
              -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=127.0.0.1:5005
            It waits until the tracer attaches; the tracer waits up to 30 s for the port.""";

    private static final long ATTACH_SECONDS = 30;
    private static final int EXIT_TRACER_FAILED = 70;

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        String attach = "127.0.0.1:5005";
        String prefix = "com.phoenix.";
        Path file = null;
        List<String> excluded = new ArrayList<>();
        for (int i = 0; i < args.length; i += 2) {
            if (i + 1 == args.length) {
                usage();
            }
            switch (args[i]) {
                case "--attach" -> attach = args[i + 1];
                case "--package" -> prefix = args[i + 1];
                case "--exclude" -> excluded.add(args[i + 1]);
                case "--out" -> file = Path.of(args[i + 1]);
                default -> usage();
            }
        }
        if (file == null || attach.indexOf(':') < 0) {
            usage();
        }

        VirtualMachine vm = attach(attach);
        System.err.println("Tracing " + prefix + "* in " + vm.name() + ' ' + vm.version() + " to " + file);
        try (TraceWriter out = new TraceWriter(file)) {
            new Tracer(vm, prefix, excluded, out).run();
            System.err.println("The traced JVM has ended. Events: " + out.total() + ' ' + out.counts());
        } catch (Exception | Error failure) {
            // Core would go on without a tracer and look like a traced run.
            vm.exit(EXIT_TRACER_FAILED);
            throw failure;
        }
    }

    static VirtualMachine attach(String address) throws Exception {
        AttachingConnector connector = Bootstrap.virtualMachineManager().attachingConnectors().stream()
                .filter(c -> c.name().equals("com.sun.jdi.SocketAttach"))
                .findFirst().orElseThrow();
        Map<String, Connector.Argument> arguments = connector.defaultArguments();
        int colon = address.lastIndexOf(':');
        arguments.get("hostname").setValue(address.substring(0, colon));
        arguments.get("port").setValue(address.substring(colon + 1));
        long deadline = System.nanoTime() + ATTACH_SECONDS * 1_000_000_000L;
        while (true) {
            try {
                return connector.attach(arguments);
            } catch (ConnectException notListeningYet) {
                if (System.nanoTime() > deadline) {
                    throw notListeningYet;
                }
                Thread.sleep(200);
            }
        }
    }

    private static void usage() {
        System.err.println(USAGE);
        System.exit(2);
    }
}
