package com.heycyan.core.connectivity.wifi;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ConfigSecuritiesCoreTest {

    @Test
    public void getSecurity_returnsNone_whenNoKnownCapability() {
        assertEquals(ConfigSecuritiesCore.SECURITY_NONE,
                ConfigSecuritiesCore.getSecurity(""));
        assertEquals(ConfigSecuritiesCore.SECURITY_NONE,
                ConfigSecuritiesCore.getSecurity("[ESS]"));
    }

    @Test
    public void getSecurity_detectsWep() {
        assertEquals(ConfigSecuritiesCore.SECURITY_WEP,
                ConfigSecuritiesCore.getSecurity("[WEP][ESS]"));
    }

    @Test
    public void getSecurity_detectsPsk() {
        assertEquals(ConfigSecuritiesCore.SECURITY_PSK,
                ConfigSecuritiesCore.getSecurity("[WPA2-PSK-CCMP][ESS]"));
    }

    @Test
    public void getSecurity_detectsEap() {
        assertEquals(ConfigSecuritiesCore.SECURITY_EAP,
                ConfigSecuritiesCore.getSecurity("[WPA2-EAP-CCMP][ESS]"));
    }

    @Test
    public void getSecurity_prefersEapOverPskAndWep() {
        assertEquals(ConfigSecuritiesCore.SECURITY_EAP,
                ConfigSecuritiesCore.getSecurity("[WEP][WPA2-PSK-CCMP][WPA2-EAP-CCMP]"));
    }

    @Test
    public void getSecurity_prefersPskOverWep() {
        assertEquals(ConfigSecuritiesCore.SECURITY_PSK,
                ConfigSecuritiesCore.getSecurity("[WEP][WPA2-PSK-CCMP]"));
    }

    @Test
    public void getSecurityPrettyPlusWps_returnsEmpty_forNullScanResult() {
        assertEquals("", ConfigSecuritiesCore.getSecurityPrettyPlusWps(null));
    }
}
