package com.glasssutdio.wear.wifi.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.Test;

public class ElvisTest {

    @Test
    public void of_wrapsValue_andIsPresent() {
        Elvis<String> elvis = Elvis.m176of("value");

        assertTrue(elvis.isPresent());
        assertEquals("value", elvis.get());
    }

    @Test
    public void of_withNull_isNotPresent() {
        Elvis<String> elvis = Elvis.m176of(null);

        assertFalse(elvis.isPresent());
        assertNull(elvis.get());
    }

    @Test
    public void empty_isNotPresent() {
        Elvis<String> elvis = Elvis.empty();

        assertFalse(elvis.isPresent());
        assertNull(elvis.get());
    }

    @Test
    public void ofNonNull_withValue_wrapsValue() {
        Elvis<String> elvis = Elvis.ofNonNull("value");

        assertTrue(elvis.isPresent());
        assertEquals("value", elvis.get());
    }

    @Test
    public void ofNonNull_withNull_throws() {
        assertThrows(NullPointerException.class, () -> Elvis.ofNonNull(null));
    }

    @Test
    public void next_appliesFunction_whenPresent() {
        Elvis<Integer> result = Elvis.m176of("hello").next(String::length);

        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(5), result.get());
    }

    @Test
    public void next_skipsFunction_whenAbsent() {
        Elvis<Integer> result = Elvis.<String>empty().next(value -> {
            throw new AssertionError("function must not be called on empty Elvis");
        });

        assertFalse(result.isPresent());
        assertNull(result.get());
    }

    @Test
    public void next_canChain() {
        Elvis<Integer> result = Elvis.m176of("  hi  ")
                .next(String::trim)
                .next(String::length);

        assertEquals(Integer.valueOf(2), result.get());
    }

    @Test
    public void orElse_returnsValue_whenPresent() {
        assertEquals("value", Elvis.m176of("value").orElse("fallback"));
    }

    @Test
    public void orElse_returnsFallback_whenAbsent() {
        assertEquals("fallback", Elvis.<String>empty().orElse("fallback"));
    }

    @Test
    public void ifPresent_invokesConsumer_whenPresent() {
        AtomicReference<String> captured = new AtomicReference<>();

        Elvis.m176of("value").ifPresent(captured::set);

        assertEquals("value", captured.get());
    }

    @Test
    public void ifPresent_doesNothing_whenAbsent() {
        Elvis.<String>empty().ifPresent(value -> {
            throw new AssertionError("consumer must not be called on empty Elvis");
        });
    }

    @Test
    public void getBoolean_returnsUnderlyingBoolean() {
        assertTrue(Elvis.m176of(Boolean.TRUE).getBoolean());
        assertFalse(Elvis.m176of(Boolean.FALSE).getBoolean());
    }

    @Test
    public void getBoolean_returnsFalse_forWrongTypeOrNull() {
        assertFalse(Elvis.m176of("not a boolean").getBoolean());
        assertFalse(Elvis.<Boolean>empty().getBoolean());
    }

    @Test
    public void getInt_returnsUnderlyingInt() {
        assertEquals(42, Elvis.m176of(42).getInt());
    }

    @Test
    public void getInt_returnsZero_forWrongTypeOrNull() {
        assertEquals(0, Elvis.m176of("not an int").getInt());
        assertEquals(0, Elvis.<Integer>empty().getInt());
    }

    @Test
    public void getLong_returnsUnderlyingLong() {
        assertEquals(9000000000L, Elvis.m176of(9000000000L).getLong());
    }

    @Test
    public void getLong_returnsZero_forWrongTypeOrNull() {
        assertEquals(0L, Elvis.m176of(1).getLong());
        assertEquals(0L, Elvis.<Long>empty().getLong());
    }

    @Test
    public void getDouble_returnsUnderlyingDouble() {
        assertEquals(3.5d, Elvis.m176of(3.5d).getDouble(), 0.0d);
    }

    @Test
    public void getDouble_returnsZero_forWrongTypeOrNull() {
        assertEquals(0.0d, Elvis.m176of(1).getDouble(), 0.0d);
        assertEquals(0.0d, Elvis.<Double>empty().getDouble(), 0.0d);
    }

    @Test
    public void get_returnsSameInstance() {
        Object value = new Object();

        assertSame(value, Elvis.m176of(value).get());
    }
}
