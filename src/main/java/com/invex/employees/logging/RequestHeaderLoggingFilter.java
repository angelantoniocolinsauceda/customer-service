package com.invex.employees.logging;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestHeaderLoggingFilter extends OncePerRequestFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestHeaderLoggingFilter.class);
    private static final String REQUEST_ID = "X-Request-ID";
    private static final int MAX_HEADER_LENGTH = 128;
    private final boolean enabled;

    public RequestHeaderLoggingFilter(@Value("${api.logging.headers.enabled:true}") boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (enabled) {
            Map<String, String> headers = new LinkedHashMap<>();
            addIfPresent(headers, request, REQUEST_ID);
            addIfPresent(headers, request, HttpHeaders.CONTENT_TYPE);
            addIfPresent(headers, request, HttpHeaders.USER_AGENT);
            LOGGER.info("HTTP request method={} path={} headers={}", request.getMethod(),
                    request.getRequestURI(), headers);
        }
        chain.doFilter(request, response);
    }

    private void addIfPresent(Map<String, String> headers, HttpServletRequest request, String name) {
        String value = request.getHeader(name);
        if (value != null) {
            headers.put(name, value.replace('\r', ' ').replace('\n', ' ')
                    .substring(0, Math.min(value.length(), MAX_HEADER_LENGTH)));
        }
    }
}
