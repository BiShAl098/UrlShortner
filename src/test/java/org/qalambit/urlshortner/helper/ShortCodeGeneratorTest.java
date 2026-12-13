package org.qalambit.urlshortner.helper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortCodeGeneratorTest {

    private final ShortCodeGenerator generator = new ShortCodeGenerator();

    @Test
    void codeHasLengthSeven() {
        String code = generator.generator();
        assertEquals(7, code.length());
    }

    @Test
    void codeUsesOnlyLettersAndDigits() {
        for (int i = 0; i < 100; i++) {
            assertTrue(generator.generator().matches("[A-Za-z0-9_-]{7}"));
        }
    }
}