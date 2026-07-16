package com.heycyan.core.connectivity.wifi;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ConnectorUtilsCoreTest {

    @Test
    public void isHexWepKey_acceptsValidLengths() {
        assertTrue(ConnectorUtilsCore.isHexWepKey("0123456789"));                 // 10
        assertTrue(ConnectorUtilsCore.isHexWepKey("0123456789abcdef0123456789")); // 26
        assertTrue(ConnectorUtilsCore.isHexWepKey(
                "0123456789abcdef0123456789ABCDEF0123456789abcdef0123456789")); // 58
    }

    @Test
    public void isHexWepKey_acceptsMixedCaseHex() {
        assertTrue(ConnectorUtilsCore.isHexWepKey("aAbBcCdDeE"));
    }

    @Test
    public void isHexWepKey_rejectsInvalidLength() {
        assertFalse(ConnectorUtilsCore.isHexWepKey(""));
        assertFalse(ConnectorUtilsCore.isHexWepKey("012345678"));   // 9
        assertFalse(ConnectorUtilsCore.isHexWepKey("01234567890")); // 11
    }

    @Test
    public void isHexWepKey_rejectsNonHexCharacters() {
        assertFalse(ConnectorUtilsCore.isHexWepKey("0123456g89")); // 'g' not hex
        assertFalse(ConnectorUtilsCore.isHexWepKey("0123 56789")); // space not hex
    }
}
