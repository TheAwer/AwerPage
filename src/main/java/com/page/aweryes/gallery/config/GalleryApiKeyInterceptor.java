package com.page.aweryes.gallery.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class GalleryApiKeyInterceptor implements HandlerInterceptor {

    private static final String HEADER_NAME = "X-API-KEY";

    private final String expectedApiKey;

    public GalleryApiKeyInterceptor(@Value("${gallery.api-key}") String expectedApiKey) {
        this.expectedApiKey = expectedApiKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String providedKey = request.getHeader(HEADER_NAME);
        if (expectedApiKey == null || expectedApiKey.isBlank() || !expectedApiKey.equals(providedKey)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "API key inválida o ausente");
            return false;
        }
        return true;
    }
}