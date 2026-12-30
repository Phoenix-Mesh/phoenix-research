// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer;

import com.phoenix.research.tracer.TraceWriter.Type;
import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.ArrayReference;
import com.sun.jdi.ClassType;
import com.sun.jdi.Field;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.Location;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.StackFrame;
import com.sun.jdi.StringReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventSet;
import com.sun.jdi.event.ModificationWatchpointEvent;
import com.sun.jdi.request.BreakpointRequest;
import com.sun.jdi.request.ClassPrepareRequest;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.EventRequestManager;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns the debug events of a running JVM into the events of a JIVE trace.
 *
 * <p>Objects are named {@code Class:n}, the n-th object of its class seen in
 * the trace, and a method invocation {@code Class:n#method:k}, the k-th
 * invocation of that method on any object of the class, as JIVE counts. A class itself, the owner of
 * static methods and fields, is {@code Class}, without a number.
 *
 * <p>A returned value is not recorded, only whether there is one. The exit of
 * a method that throws is not seen; it is written with
 * {@code value=<exception>} when the thread is next seen higher on its stack.
 */
final class Tracer {

    static final String OUTSIDE = "SYSTEM";

    private enum Stop { ENTRY, ENTRY_AND_LOOP, ENTRY_AND_RETURN, RETURN }

    private record Invocation(int depth, Method method, String label, String source, int line, String caller,
            String callerSource, int callerLine) {
    }

    /** What is fixed for a method: the same for every invocation. */
    private record MethodInfo(boolean constructor, boolean staticMethod, String owner,
            String name, List<LocalVariable> arguments) {
    }

    private final VirtualMachine vm;
    private final String packagePrefix;
    private final Set<String> excluded;
    private final TraceWriter out;

    private final Map<Long, String> objectNames = new HashMap<>();
    private final Map<String, Integer> objectsPerClass = new HashMap<>();
    private final Map<String, Integer> invocations = new HashMap<>();
    private final Map<Long, Deque<Invocation>> stacks = new HashMap<>();
    private final Set<Long> prepared = new HashSet<>();

    // Each of these costs a round trip to the traced JVM, which waits for it.
    private final Map<Long, String> threadNames = new HashMap<>();
    private final Map<Method, MethodInfo> methods = new HashMap<>();

    /**
     * @param packagePrefix only classes whose name starts with it are traced
     * @param excluded JDI class patterns to leave out
     */
    Tracer(VirtualMachine vm, String packagePrefix, List<String> excluded, TraceWriter out) {
        this.vm = vm;
        this.packagePrefix = packagePrefix;
        this.excluded = Set.copyOf(excluded);
        this.out = out;
    }

    /** Traces until the JVM ends or the connection closes. */
    void run() throws IOException, InterruptedException {
        request();
        vm.resume();
        try {
            while (true) {
                EventSet events = vm.eventQueue().remove();
                for (Event event : events) {
                    handle(event);
                }
                events.resume();
            }
        } catch (VMDisconnectedException end) {
            // The traced JVM has ended.
        }
    }

    private void request() throws IOException {
        EventRequestManager requests = vm.eventRequestManager();

        ClassPrepareRequest prepare = requests.createClassPrepareRequest();
        prepare.addClassFilter(packagePrefix + "*");
        excluded.forEach(prepare::addClassExclusionFilter);
        prepare.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
        prepare.enable();

        for (ReferenceType type : vm.allClasses()) {
            if (type.isPrepared()) {
                watch(type, "SYSTEM");
            }
        }
    }

    /** Guice's generated helper classes are left out: they are not the program's. */
    private boolean traced(ReferenceType type) {
        String name = type.name();
        return name.startsWith(packagePrefix) && !name.contains("$$FastClassByGuice$$") && excluded.stream().noneMatch(pattern ->
                pattern.endsWith("*") ? name.startsWith(pattern.substring(0, pattern.length() - 1))
                        : name.equals(pattern));
    }

    /**
     * Asks for every entry to and return from the class's own methods, and
     * every write to its own fields, static ones included.
     *
     * <p>Entries and returns are breakpoints, not JDI method events: with
     * those the JVM reports every method it runs, the JDK's included, before
     * any class filter applies, and Core becomes too slow to behave normally.
     */
    private void watch(ReferenceType type, String thread) throws IOException {
        if (!traced(type) || !prepared.add(type.classObject().uniqueID())) {
            return;
        }
        out.write(thread, OUTSIDE, 0, Type.TYPE_LOAD, "class=" + shortName(type));
        for (Method method : type.methods()) {
            if (!method.isAbstract() && !method.isNative() && !skipped(method)) {
                Bytecode code = Bytecode.of(method.bytecodes());
                if (code.returns().contains(0)) {
                    // An empty method. Two breakpoints here would report the return first.
                    breakAt(method, 0, Stop.ENTRY_AND_RETURN);
                    continue;
                }
                breakAt(method, 0, code.loopsToStart() ? Stop.ENTRY_AND_LOOP : Stop.ENTRY);
                for (int index : code.returns()) {
                    breakAt(method, index, Stop.RETURN);
                }
            }
        }
        for (Field field : type.fields()) {
            if (!field.isSynthetic()) {
                var request = vm.eventRequestManager().createModificationWatchpointRequest(field);
                request.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                request.enable();
            }
        }
    }

    private void breakAt(Method method, int index, Stop stop) {
        BreakpointRequest request =
                vm.eventRequestManager().createBreakpointRequest(method.locationOfCodeIndex(index));
        request.putProperty(Stop.class, stop);
        request.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
        request.enable();
    }

    private void handle(Event event) throws IOException {
        try {
            if (event instanceof ClassPrepareEvent prepare) {
                watch(prepare.referenceType(), prepare.thread().name());
            } else if (event instanceof BreakpointEvent breakpoint) {
                Stop stop = (Stop) breakpoint.request().getProperty(Stop.class);
                if (stop == Stop.RETURN) {
                    returned(breakpoint);
                } else {
                    entered(breakpoint, stop);
                    if (stop == Stop.ENTRY_AND_RETURN) {
                        returned(breakpoint);
                    }
                }
            } else if (event instanceof ModificationWatchpointEvent write) {
                fieldWritten(write);
            }
        } catch (IncompatibleThreadStateException impossible) {
            throw new IllegalStateException("event thread not suspended", impossible);
        }
    }

    private void entered(BreakpointEvent event, Stop stop) throws IOException, IncompatibleThreadStateException {
        Location at = event.location();
        MethodInfo method = info(at.method());
        ThreadReference thread = event.thread();
        String threadName = threadName(thread);
        int depth = thread.frameCount();
        Deque<Invocation> stack = stacks.computeIfAbsent(thread.uniqueID(), k -> new ArrayDeque<>());
        if (stop == Stop.ENTRY_AND_LOOP && !stack.isEmpty() && stack.peek().depth() == depth
                && stack.peek().method().equals(at.method())) {
            return; // a loop back to the first instruction, not a call
        }
        unwind(stack, depth, threadName);

        List<StackFrame> top = thread.frames(0, Math.min(2, depth));
        StackFrame frame = top.get(0);
        ObjectReference self = method.staticMethod() ? null : frame.thisObject();
        String owner = self == null ? method.owner() : name(self);

        String caller = OUTSIDE;
        String callerSource = OUTSIDE;
        int callerLine = 0;
        if (top.size() == 2 && !stack.isEmpty() && stack.peek().depth() == depth - 1) {
            caller = stack.peek().label();
            Location call = top.get(1).location();
            callerSource = source(call);
            callerLine = call.lineNumber();
        }

        // Fields start before the constructor of the object's own class runs,
        // so its entry is the first sight of the object.
        if (method.constructor() && self != null
                && owner.startsWith(method.owner() + ':')) {
            out.write(threadName, callerSource, callerLine, Type.NEW_OBJECT, "object=" + owner);
        }

        String type = self == null ? owner : shortName(self.referenceType());
        String label = owner + '#' + method.name() + ':'
                + invocations.merge(type + '#' + method.name(), 1, Integer::sum);
        stack.push(new Invocation(depth, at.method(), label, source(at), at.lineNumber(), caller, callerSource, callerLine));

        out.write(threadName, callerSource, callerLine, Type.METHOD_CALL,
                "caller=" + caller + ", target=" + label);
        out.write(threadName, source(at), at.lineNumber(), Type.METHOD_ENTERED, "");
        arguments(threadName, frame, method, label, at);
    }

    private void arguments(String threadName, StackFrame frame, MethodInfo method, String label, Location at)
            throws IOException {
        if (method.arguments().isEmpty()) {
            return;
        }
        Map<LocalVariable, Value> values = frame.getValues(method.arguments());
        for (LocalVariable argument : method.arguments()) {
            out.write(threadName, source(at), at.lineNumber(), Type.VARIABLE_WRITE,
                    "context=" + label + ", " + argument.name() + '=' + describe(values.get(argument)));
        }
    }

    private MethodInfo info(Method method) {
        return methods.computeIfAbsent(method, m -> {
            ReferenceType type = m.declaringType();
            boolean constructor = m.isConstructor();
            return new MethodInfo(constructor, m.isStatic(), shortName(type),
                    constructor ? shortName(type) : m.name(), arguments(m));
        });
    }

    /**
     * The parameters written in the source. The compiler adds hidden ones, for
     * the variables an anonymous class captures and for enum constants. They
     * have no name, and the JVM refuses to read them (JDWP error 35), so
     * StackFrame#getArgumentValues, which asks for all, cannot be used.
     */
    private static List<LocalVariable> arguments(Method method) {
        try {
            return method.arguments();
        } catch (AbsentInformationException compiledWithoutNames) {
            return List.of();
        }
    }

    private void returned(BreakpointEvent event) throws IOException, IncompatibleThreadStateException {
        ThreadReference thread = event.thread();
        Deque<Invocation> stack = stacks.get(thread.uniqueID());
        if (stack == null) {
            return; // entered before the tracer attached
        }
        int depth = thread.frameCount();
        unwind(stack, depth + 1, threadName(thread));
        if (stack.isEmpty() || stack.peek().depth() != depth) {
            return;
        }
        leave(stack.pop(), threadName(thread), isVoid(event.location().method()) ? "<void>" : "<value>", event.location());
    }

    private static boolean isVoid(Method method) {
        return method.returnTypeName().equals("void");
    }

    /** Ends the invocations at {@code depth} or deeper: they threw. */
    private void unwind(Deque<Invocation> stack, int depth, String threadName) throws IOException {
        while (!stack.isEmpty() && stack.peek().depth() >= depth) {
            leave(stack.pop(), threadName, "<exception>", null);
        }
    }

    private void leave(Invocation invocation, String threadName, String value, Location at) throws IOException {
        String source = at == null ? invocation.source() : source(at);
        int line = at == null ? invocation.line() : at.lineNumber();
        out.write(threadName, source, line, Type.METHOD_EXIT,
                "returner=" + invocation.label() + ", value=" + value);
        out.write(threadName, invocation.callerSource(), invocation.callerLine(), Type.METHOD_RETURNED, "");
    }

    private void fieldWritten(ModificationWatchpointEvent event) throws IOException {
        ObjectReference object = event.object();
        String context = object == null ? shortName(event.field().declaringType()) : name(object);
        Location at = event.location();
        out.write(threadName(event.thread()), source(at), at.lineNumber(), Type.FIELD_WRITE,
                "context=" + context + ", " + event.field().name() + '=' + describe(event.valueToBe()));
    }

    /** Code the compiler wrote, except lambda bodies, which are the program's own. */
    private static boolean skipped(Method method) {
        return method.isStaticInitializer()
                || (method.isSynthetic() || method.isBridge()) && !method.name().startsWith("lambda$");
    }

    /** The name when first seen; Core names its threads before they start. */
    private String threadName(ThreadReference thread) {
        return threadNames.computeIfAbsent(thread.uniqueID(), id -> thread.name());
    }

    private String describe(Value value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof StringReference) {
            // Never the text: strings hold session tokens and passwords.
            return "String";
        }
        if (value instanceof ArrayReference array) {
            return shortName(array.referenceType());
        }
        if (value instanceof ObjectReference object) {
            return name(object);
        }
        return value.toString();
    }

    private String name(ObjectReference object) {
        return objectNames.computeIfAbsent(object.uniqueID(), id -> {
            String type = shortName(object.referenceType());
            return type + ':' + objectsPerClass.merge(type, 1, Integer::sum);
        });
    }

    private static String shortName(ReferenceType type) {
        String name = type.name();
        if (type instanceof ClassType && name.indexOf('/') > 0) {
            name = name.substring(0, name.indexOf('/')); // hidden class of a lambda
        }
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private static String source(Location location) {
        try {
            return location.sourceName();
        } catch (AbsentInformationException compiledWithoutSource) {
            return shortName(location.declaringType());
        }
    }
}
