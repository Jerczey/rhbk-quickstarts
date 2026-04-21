package org.keycloak.quickstart.random.writeable;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;

final class Randomizer {

    private static final String CONFIG_FILE = "/randomizer.properties";
    private static final String MIN_SECONDS_KEY = "delay.min.seconds";
    private static final String MAX_SECONDS_KEY = "delay.max.seconds";
    private static final double DEFAULT_MIN_SECONDS = 3.0d;
    private static final double DEFAULT_MAX_SECONDS = 6.0d;

    private final double minSeconds;
    private final double maxSeconds;

    Randomizer() {
        Properties config = loadConfig();
        double configuredMin = parseSeconds(config.getProperty(MIN_SECONDS_KEY), DEFAULT_MIN_SECONDS);
        double configuredMax = parseSeconds(config.getProperty(MAX_SECONDS_KEY), DEFAULT_MAX_SECONDS);
        if (configuredMin > configuredMax) {
            this.minSeconds = configuredMax;
            this.maxSeconds = configuredMin;
        } else {
            this.minSeconds = configuredMin;
            this.maxSeconds = configuredMax;
        }
    }

    double nextDelaySeconds() {
        if (Double.compare(minSeconds, maxSeconds) == 0) {
            return minSeconds;
        }
        return ThreadLocalRandom.current().nextDouble(minSeconds, maxSeconds);
    }

    private Properties loadConfig() {
        Properties config = new Properties();
        try (InputStream is = Randomizer.class.getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                config.load(is);
            }
        } catch (IOException ignored) {
            // Keep defaults when config cannot be read.
        }
        return config;
    }

    private double parseSeconds(String value, double defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }
}
