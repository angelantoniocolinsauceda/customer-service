package com.invex.employees;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.invex.employees.logging.RequestHeaderLoggingFilter;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestHeaderLoggingFilterTest {
    @Test
    void logsAllowedHeadersWithoutCredentialsOrLineBreaks() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(RequestHeaderLoggingFilter.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/employees");
            request.addHeader("X-Request-ID", "request-1\nforged");
            request.addHeader("Authorization", "Basic sensitive-value");
            request.addHeader("User-Agent", "integration-test");

            new RequestHeaderLoggingFilter(true).doFilter(request,
                    new MockHttpServletResponse(), new MockFilterChain());

            String message = appender.list.get(0).getFormattedMessage();
            assertTrue(message.contains("request-1 forged"));
            assertTrue(message.contains("integration-test"));
            assertFalse(message.contains("sensitive-value"));
            assertFalse(message.contains("\n"));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }
}
