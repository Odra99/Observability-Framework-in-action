package com.observability.metrics;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;

import java.io.IOException;

public class OutboundMetricsInterceptor implements ClientHttpRequestInterceptor {

    private DoubleHistogram dbQueryDuration;
    private LongCounter dbQueryCounter;
    private LongCounter dbQueryErrorCounter;

    public OutboundMetricsInterceptor(Meter meter) {
        this.dbQueryDuration = meter.histogramBuilder("http.client.outbound.duration")
                .setDescription("Duration of outbound call")
                .setUnit("ms")
                .build();
        this.dbQueryCounter = meter.counterBuilder("http.client.outbound.count")
                .setDescription("Total number of outbound call executed")
                .setUnit("1")
                .build();
        this.dbQueryErrorCounter = meter.counterBuilder("http.client.outbound.error.count")
                .setDescription("Total number of failed outbound call")
                .setUnit("1")
                .build();
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        long startTime = System.currentTimeMillis();
        Attributes attributes = Attributes.builder()
                .put("outbound.uri", request.getURI().getPath().toString())
                .put("outbound.url", request.getURI().toURL().toString())
                .put("outbound.method", request.getMethod().toString())
                .put("outbound.host", request.getURI().getHost())
                .build();
        dbQueryCounter.add(1, attributes);
        ClientHttpResponse response;
        try {
            response = execution.execute(request, body);
        } catch (Exception e) {
            dbQueryErrorCounter.add(1, attributes);
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            dbQueryDuration.record(duration, attributes);
        }
        return response;

    }
}