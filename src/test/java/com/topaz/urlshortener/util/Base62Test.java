package com.topaz.urlshortener.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Base62Test {

    @Test
    public void shouldEncodeZero() {
        assertEquals("0", Base62.encode(0));
    }

    @Test
    public void shouldEncodeSingleDigit() {
        assertEquals("a", Base62.encode(10));
    }

    @Test
    public void shouldEncodeLargeNumber() {
        String result = Base62.encode(1_000_000L);
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    public void shouldGenerateUniqueCodesForSequentialIds() {
        String code1 = Base62.encode(1);
        String code2 = Base62.encode(2);
        String code3 = Base62.encode(3);
        assertNotEquals(code1, code2);
        assertNotEquals(code2, code3);
    }

    @Test
    public void shouldGenerateShortCodes() {
        String code = Base62.encode(999_999_999L);
        assertTrue(code.length() <= 6);
    }
}
