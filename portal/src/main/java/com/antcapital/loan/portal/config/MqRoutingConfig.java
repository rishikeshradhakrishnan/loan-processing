package com.antcapital.loan.portal.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

@Configuration
public class MqRoutingConfig {

    private static final Logger log = LoggerFactory.getLogger(MqRoutingConfig.class);

    @Bean(name = "externalRoutingPredicate")
    public Predicate<LocalTime> externalRoutingPredicate(PortalProperties props) {
        List<String> raw = props.getExternalMq().getWindows();
        if (raw == null || raw.isEmpty()) {
            return new EmptyWindowPredicate();
        }
        List<Window> windows = new ArrayList<Window>();
        for (String entry : raw) {
            try {
                windows.add(Window.parse(entry));
            } catch (RuntimeException ex) {
                log.warn("Ignoring malformed external-mq window '{}': {}", entry, ex.getMessage());
            }
        }
        if (windows.isEmpty()) {
            return new EmptyWindowPredicate();
        }
        return new WindowsPredicate(Collections.unmodifiableList(windows));
    }

    private static final class EmptyWindowPredicate implements Predicate<LocalTime> {
        @Override
        public boolean test(LocalTime time) {
            return false;
        }
    }

    private static final class WindowsPredicate implements Predicate<LocalTime> {

        private final List<Window> windows;

        WindowsPredicate(List<Window> windows) {
            this.windows = windows;
        }

        @Override
        public boolean test(LocalTime time) {
            if (time == null) {
                return false;
            }
            for (Window w : windows) {
                if (w.contains(time)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final class Window {

        private final LocalTime start;
        private final LocalTime end;

        private Window(LocalTime start, LocalTime end) {
            this.start = start;
            this.end = end;
        }

        static Window parse(String spec) {
            if (spec == null) {
                throw new IllegalArgumentException("window spec is null");
            }
            String trimmed = spec.trim();
            int dash = trimmed.indexOf('-');
            if (dash < 0) {
                throw new IllegalArgumentException("expected HH:mm-HH:mm, got '" + spec + "'");
            }
            LocalTime s = LocalTime.parse(trimmed.substring(0, dash).trim());
            LocalTime e = LocalTime.parse(trimmed.substring(dash + 1).trim());
            return new Window(s, e);
        }

        boolean contains(LocalTime time) {
            if (!end.isBefore(start)) {
                return !time.isBefore(start) && !time.isAfter(end);
            }
            // Window crosses midnight (e.g. 23:00-00:30): the interval wraps.
            Duration sinceStart = Duration.between(start, time);
            return !time.isBefore(start) || !time.isAfter(end) || sinceStart.isZero();
        }
    }
}
