package com.demo.payment.gateway.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Objects;
import java.util.UUID;

import static com.demo.payment.gateway.utils.Constants.HEADER_IDEMPOTENCY_KEY;

@Component
public class CorrelationIdFilter implements Filter {

    private static final String CORRELATION_ID = "Correlation-Id";

    @Override
    public void doFilter(
        ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
        throws IOException, ServletException {
        var correlationId = ((HttpServletRequest) servletRequest).getHeader(HEADER_IDEMPOTENCY_KEY);
        if (Objects.isNull(correlationId)) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put(CORRELATION_ID, correlationId);
        try {
            filterChain.doFilter(servletRequest, servletResponse);
        } finally {
            MDC.remove(CORRELATION_ID);
        }
    }
}
