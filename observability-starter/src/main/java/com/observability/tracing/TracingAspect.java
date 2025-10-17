package com.observability.tracing;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TracingAspect {

    private final Tracer tracer;

    public TracingAspect(Tracer tracer) {
        this.tracer = tracer;
    }

    @Around("@within(org.springframework.stereotype.Service) || " +
         "@within(org.springframework.stereotype.Repository) ")
         public Object traceMethod(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        String className = signature.getDeclaringTypeName();
        String methodName = signature.getName();

        String prefix = className.contains("Repository") ? "repo." : "service.";
        String spanName = prefix + className + "." + methodName;
         Span span = tracer.spanBuilder(spanName)
            .setParent(Context.current()) 
            .startSpan();

        try (Scope scope = span.makeCurrent()) {
            span.setAttribute("class", className);
            span.setAttribute("method", methodName);

            Object[] args = pjp.getArgs();
            for (int i = 0; i < args.length; i++) {
                span.setAttribute("arg." + i, args[i] != null ? args[i].toString() : "null");
            }

            Object result = pjp.proceed();

            if (result != null) {
                span.setAttribute("return.type", result.getClass().getSimpleName());
            }

            return result;
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR);
            throw e;
        } finally {
            span.end();
        }
    }
}
