package com.page.aweryes.games.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * NOTA: no tengo el GalleryApiKeyInterceptor.java original, así que este es
 * un equivalente inferido. Si tu interceptor de gallery usa otro nombre de
 * header (no "X-API-Key") o valida distinto, ajustá acá para mantener
 * consistencia entre ambos módulos.
 */
@Component
public class GamesApiKeyInterceptor implements HandlerInterceptor {

    private final String apiKey;

    public GamesApiKeyInterceptor(@Value("${games.api-key}") String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        // Las lecturas (listado/detalle) quedan públicas; solo se protege
        // la creación de juegos y la subida de archivos.
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String provided = request.getHeader("X-API-Key");
        if (provided == null || !provided.equals(apiKey)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "API key inválida o ausente");
            return false;
        }
        return true;
    }
}
