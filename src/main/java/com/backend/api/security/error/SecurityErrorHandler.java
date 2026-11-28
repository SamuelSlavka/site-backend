package com.backend.api.security.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(SecurityErrorHandler.class);

    public void commence(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final AuthenticationException e)
            throws IOException {

        // expected for every anonymous request to a protected endpoint, so not an error
        logger.debug("Unauthorized {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error -> Unauthorized");
    }
}
