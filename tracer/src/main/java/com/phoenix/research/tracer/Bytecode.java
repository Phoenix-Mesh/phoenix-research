// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds the return instructions of a method, and whether it jumps back to its
 * first instruction.
 */
record Bytecode(List<Integer> returns, boolean loopsToStart) {

    /** Length of each instruction, by opcode; 0 for the three of variable length. */
    private static final String LENGTHS =
            "11111111111111112323322222111111"
            + "11111111111111111111112222211111"
            + "11111111111111111111111111111111"
            + "11111111111111111111111111111111"
            + "11113111111111111111111113333333"
            + "33333333320011111133333335532311"
            + "3311043355";

    private static final int GOTO = 167;
    private static final int TABLESWITCH = 170;
    private static final int LOOKUPSWITCH = 171;
    private static final int IRETURN = 172;
    private static final int RETURN = 177;
    private static final int WIDE = 196;
    private static final int IINC = 132;
    private static final int GOTO_W = 200;

    static Bytecode of(byte[] code) {
        List<Integer> returns = new ArrayList<>();
        boolean loops = false;
        for (int at = 0; at < code.length;) {
            int op = code[at] & 0xff;
            if (op >= IRETURN && op <= RETURN) {
                returns.add(at);
            }
            boolean branch = op >= 153 && op <= GOTO || op == 198 || op == 199;
            if (branch && at + (short) (code[at + 1] << 8 | code[at + 2] & 0xff) == 0
                    || op == GOTO_W && at + int32(code, at + 1) == 0) {
                loops = true;
            }
            at += length(code, at, op);
        }
        return new Bytecode(returns, loops);
    }

    private static int length(byte[] code, int at, int op) {
        int aligned = (at + 4) & ~3;
        return switch (op) {
            case TABLESWITCH -> aligned - at + 12
                    + 4 * (int32(code, aligned + 8) - int32(code, aligned + 4) + 1);
            case LOOKUPSWITCH -> aligned - at + 8 + 8 * int32(code, aligned + 4);
            case WIDE -> (code[at + 1] & 0xff) == IINC ? 6 : 4;
            default -> {
                if (op >= LENGTHS.length() || LENGTHS.charAt(op) == '0') {
                    throw new IllegalArgumentException("opcode " + op + " at " + at);
                }
                yield LENGTHS.charAt(op) - '0';
            }
        };
    }

    private static int int32(byte[] code, int at) {
        return (code[at] & 0xff) << 24 | (code[at + 1] & 0xff) << 16
                | (code[at + 2] & 0xff) << 8 | code[at + 3] & 0xff;
    }
}
