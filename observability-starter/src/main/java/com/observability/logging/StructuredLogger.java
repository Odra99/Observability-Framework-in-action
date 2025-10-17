package com.observability.logging;

import io.opentelemetry.api.trace.Span;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StructuredLogger {

    private static final List<String> CONTEXT_KEYS = Arrays.asList(
            "trace_id", "span_id", "service.name", "api", "method", "url", "query_params",
            "start_time", "end_time", "duration_ms", "response_status");

    private final Logger logger;
   
    private final String serviceName;
    private final Set<String> sensitiveKeys;

    public StructuredLogger(String serviceName, List<String> sensitiveKeys) {
        this.logger = LoggerFactory.getLogger(StructuredLogger.class);
        this.serviceName = serviceName;
        this.sensitiveKeys = new HashSet<>(sensitiveKeys);
    }

    private void enrichMDC() {
        Span current = Span.current();
        MDC.put("trace_id", current.getSpanContext().isValid() ? current.getSpanContext().getTraceId() : "unknown");
        MDC.put("span_id", current.getSpanContext().isValid() ? current.getSpanContext().getSpanId() : "unknown");
        MDC.put("service.name", serviceName);
    }

    private void clearContext() {
        CONTEXT_KEYS.forEach(MDC::remove);
    }

    private void addDuration() {
        String start = MDC.get("start_time");
        if (start != null) {
            long end = System.currentTimeMillis();
            MDC.put("end_time", String.valueOf(end));
            MDC.put("duration_ms", String.valueOf(end - Long.parseLong(start)));
        }
    }

    private String sanitizeQuery(String query) {
        if (query == null || query.isBlank())
            return query;

        for (String key : sensitiveKeys) {
            query = query.replaceAll("(?i)(" + key + ")=([^&]*)", "$1=****");
        }
        return query;
    }

    public void apiStart(HttpServletRequest request) {
        enrichMDC();
        String pathPattern = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        MDC.put("api", pathPattern);
        MDC.put("method", request.getMethod());
        MDC.put("url", request.getRequestURI());
        MDC.put("start_time", String.valueOf(System.currentTimeMillis()));
        MDC.put("query_params", sanitizeQuery(request.getQueryString()));

        logger.info(LogMarkers.API_START, "API call started: {} {}", request.getMethod(), pathPattern);

    }

    public void apiEnd(HttpServletResponse response) {
        enrichMDC();
        addDuration();
        Integer statusCode = (response != null) ? response.getStatus() : 500;
        if (statusCode == null || statusCode >= 400) {
            logger.error(LogMarkers.API_END, "API call ended with error: status={}", statusCode);
        } else {
            logger.info(LogMarkers.API_END, "API call ended: status={}", statusCode);
        }
        clearContext();
    }

    public void outboundStart(HttpRequest request) {
        clearContext();
        enrichMDC();
        MDC.put("api", request.getURI().getPath());
        MDC.put("method", request.getMethod().toString());
        MDC.put("url", request.getURI().toString());
        MDC.put("start_time", String.valueOf(System.currentTimeMillis()));
        MDC.put("query_params", sanitizeQuery(request.getURI().getQuery()));

        logger.info(LogMarkers.OUTBOUND_START, "Outbound call started: {} {}", request.getMethod().toString(),
                request.getURI().toString());
    }

    public void outboundEnd(ClientHttpResponse response) {
        enrichMDC();
        addDuration();
        try {
            int statusCode = response.getStatusCode().value();
            if (statusCode >= 400) {
                logger.error(LogMarkers.OUTBOUND_END, "Outbound call ended with error: status={}", statusCode);
            } else {

                logger.info(LogMarkers.OUTBOUND_END, "Outbound call ended: status={}", statusCode);
            }
        } catch (Exception e) {
            logger.error(LogMarkers.OUTBOUND_END, "Outbound call ended with error");
        }
        clearContext();
    }
}
