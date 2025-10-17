package com.observability.tracing;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import io.opentelemetry.api.trace.Span;

import java.io.IOException;

public class OutboundTracingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        Span spanActual = Span.current();
        if (spanActual != null && spanActual.getSpanContext().isValid()) {
            spanActual.updateName(request.getMethod().toString() + " " + request.getURI().getPath());
        }
        return execution.execute(request, body);

    }
}