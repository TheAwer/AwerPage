package com.page.aweryes.albummaker.config;

import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

/**
 * Resuelve qué 5 colores le corresponden al fondo low-poly.
 *
 * - resolveIndex(): la landing es la ÚNICA sección con variación según la
 *   hora del SERVIDOR.
 * - resolveSection(String): el resto de las secciones (album, y cualquier
 *   futura) tienen una paleta fija de 5 colores, sin franjas horarias.
 *
 * Cada @Controller de página llama al método que le corresponde y agrega
 * el resultado al Model como "lowpolyColors" antes de devolver la vista.
 */
@Service
public class LowPolyColorResolver {

    private static final List<String> HARD_FALLBACK =
            List.of("#6C63FF", "#00C2A8", "#FF6B6B", "#FFC145", "#8E44AD");

    private final LowPolyProperties properties;

    public LowPolyColorResolver(LowPolyProperties properties) {
        this.properties = properties;
    }

    /** Paleta de la landing, elegida según la hora actual del servidor. */
    public List<String> resolveIndex() {
        TimeRange range = TimeRange.forHour(LocalTime.now().getHour());
        List<String> colors = properties.getIndex().forRange(range);
        return (colors == null || colors.isEmpty()) ? HARD_FALLBACK : colors;
    }

    /**
     * Paleta fija de una sección (ej. "album"). Sin variación horaria.
     * Si la sección no está configurada, cae a "default".
     */
    public List<String> resolveSection(String section) {
        List<String> colors = properties.getSections().get(section);
        if (colors == null || colors.isEmpty()) {
            colors = properties.getSections().get("default");
        }
        return (colors == null || colors.isEmpty()) ? HARD_FALLBACK : colors;
    }
}
