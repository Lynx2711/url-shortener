package com.example.urlshortener.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Base62ServiceTest {

    private final Base62Service base62Service = new Base62Service();

    @Test
    void testEncodeAndDecode() {
        long originalId = 123456789L;
        String encoded = base62Service.encode(originalId);
        assertNotNull(encoded);
        assertFalse(encoded.isEmpty());

        long decoded = base62Service.decode(encoded);
        assertEquals(originalId, decoded);
    }

    @Test
    void testZero() {
        assertEquals("0", base62Service.encode(0));
        assertEquals(0, base62Service.decode("0"));
    }

    @Test
    void testLargeNumber() {
        long large = Long.MAX_VALUE;
        String encoded = base62Service.encode(large);
        assertEquals(large, base62Service.decode(encoded));
    }
}
