package com.observability.logging;

import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.util.Map;

public class OutboundLoggingInterceptor implements ClientHttpRequestInterceptor {

    private final StructuredLogger structuredLogger;

    public OutboundLoggingInterceptor(StructuredLogger structuredLogger) {
        this.structuredLogger = structuredLogger;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        Map<String, String> originalContext = MDC.getCopyOfContextMap();
        structuredLogger.outboundStart(request);
        ClientHttpResponse response = execution.execute(request, body);
        structuredLogger.outboundEnd(response);
        MDC.setContextMap(originalContext);
        return response;

    }
}