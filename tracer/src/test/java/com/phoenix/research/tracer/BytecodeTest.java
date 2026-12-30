// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BytecodeTest {

    private static Bytecode scan(int... code) {
        byte[] bytes = new byte[code.length];
        for (int i = 0; i < code.length; i++) {
            bytes[i] = (byte) code[i];
        }
        return Bytecode.of(bytes);
    }

    @Test
    void operandsAreNotTakenForReturns() {
        // bipush 177; pop; return
        assertEquals(List.of(3), scan(16, 177, 87, 177).returns());
    }

    @Test
    void skipsSwitches() {
        // iconst_0; tableswitch 0..1; return; ireturn
        assertEquals(List.of(24, 25), scan(3, 170, 0, 0,
                0, 0, 0, 23, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 23, 0, 0, 0, 23,
                177, 172).returns());
        // iconst_0; lookupswitch, one pair; return
        assertEquals(List.of(20), scan(3, 171, 0, 0,
                0, 0, 0, 19, 0, 0, 0, 1, 0, 0, 0, 5, 0, 0, 0, 19,
                177).returns());
    }

    @Test
    void seesAJumpBackToTheStart() {
        // nop; goto 0
        assertTrue(scan(0, 167, 255, 255).loopsToStart());
        // nop; goto 1
        assertFalse(scan(0, 167, 0, 0).loopsToStart());
    }
}
