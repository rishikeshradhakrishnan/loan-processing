package com.antcapital.loan.portal.config;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MqRoutingConfigTest {

    private final MqRoutingConfig config = new MqRoutingConfig();

    @Test
    void emptyWindowListReturnsFalse() {
        PortalProperties props = propsWithWindows(Collections.<String>emptyList());
        Predicate<LocalTime> p = config.externalRoutingPredicate(props);

        assertFalse(p.test(LocalTime.of(0, 0)));
        assertFalse(p.test(LocalTime.of(12, 30)));
        assertFalse(p.test(LocalTime.of(23, 59)));
    }

    @Test
    void singleWindowMatchesOnlyInsideRange() {
        PortalProperties props = propsWithWindows(Collections.singletonList("23:00-23:59"));
        Predicate<LocalTime> p = config.externalRoutingPredicate(props);

        assertTrue(p.test(LocalTime.of(23, 30)));
        assertTrue(p.test(LocalTime.of(23, 0)));
        assertTrue(p.test(LocalTime.of(23, 59)));
        assertFalse(p.test(LocalTime.of(22, 59)));
        assertFalse(p.test(LocalTime.of(0, 0)));
    }

    @Test
    void multipleWindowsMatchAnyMember() {
        PortalProperties props = propsWithWindows(Arrays.asList("00:00-00:09", "12:00-12:30"));
        Predicate<LocalTime> p = config.externalRoutingPredicate(props);

        assertTrue(p.test(LocalTime.of(0, 5)));
        assertTrue(p.test(LocalTime.of(12, 15)));
        assertFalse(p.test(LocalTime.of(0, 10)));
        assertFalse(p.test(LocalTime.of(11, 59)));
        assertFalse(p.test(LocalTime.of(13, 0)));
    }

    @Test
    void malformedEntriesAreIgnoredButValidOnesStillApply() {
        PortalProperties props = propsWithWindows(Arrays.asList("not-a-window", "08:00-08:30"));
        Predicate<LocalTime> p = config.externalRoutingPredicate(props);

        assertTrue(p.test(LocalTime.of(8, 15)));
        assertFalse(p.test(LocalTime.of(7, 59)));
    }

    private PortalProperties propsWithWindows(java.util.List<String> windows) {
        PortalProperties props = new PortalProperties();
        props.getExternalMq().setWindows(windows);
        return props;
    }
}
