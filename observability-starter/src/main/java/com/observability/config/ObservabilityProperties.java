package com.observability.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "observability")
public class ObservabilityProperties {

    private final Logging logging = new Logging();
    private final Metrics metrics = new Metrics();
    private final Tracing tracing = new Tracing();
    private final Service service = new Service();

    public Logging getLogging() {
        return logging;
    }

    public Service getService() {
        return service;
    }

    public Tracing getTracing() {
        return tracing;
    }

    public Metrics getMetrics() {
        return metrics;
    }

    public static class Logging {
        private List<String> sanitizeKeys = List.of();

        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<String> getSanitizeKeys() {
            return sanitizeKeys;
        }

        public void setSanitizeKeys(List<String> sanitizeKeys) {
            this.sanitizeKeys = sanitizeKeys;
        }

    }

    public static class Tracing {
        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

    }

    public static class Metrics {
        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

    }

    public static class Service {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}