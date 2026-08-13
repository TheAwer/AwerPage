package com.page.aweryes.albummaker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Colores del fondo low-poly, elegidos por código (application.properties),
 * nunca desde el HTML/JS.
 *
 * Hay dos formas de paleta:
 *
 * 1) "index": la ÚNICA sección con variación por hora del servidor.
 *    Tiene 4 listas de 5 colores, una por cada {@link TimeRange}.
 *
 *      lowpoly.index.morning[0]=#6C63FF
 *      lowpoly.index.afternoon[0]=...
 *      lowpoly.index.evening[0]=...
 *      lowpoly.index.night[0]=...
 *
 * 2) "sections": el resto de las secciones (album, y cualquier futura),
 *    cada una con UNA sola paleta fija de 5 colores, sin franjas horarias.
 *
 *      lowpoly.sections.album[0]=#6C63FF
 *      lowpoly.sections.album[1]=#00C2A8
 *      ...
 *
 *    Si una sección no está configurada, se usa "default".
 */
@Component
@ConfigurationProperties(prefix = "lowpoly")
public class LowPolyProperties {

    /** Única paleta con variación horaria: la de "index". */
    private TimeRangeColors index = new TimeRangeColors();

    /** sectionName -> paleta fija de 5 colores. Claves típicas: "default", "album". */
    private Map<String, List<String>> sections = new HashMap<>();

    public TimeRangeColors getIndex() {
        return index;
    }

    public void setIndex(TimeRangeColors index) {
        this.index = index;
    }

    public Map<String, List<String>> getSections() {
        return sections;
    }

    public void setSections(Map<String, List<String>> sections) {
        this.sections = sections;
    }

    /** Paleta con 5 colores por cada uno de los 4 rangos horarios (solo para "index"). */
    public static class TimeRangeColors {

        private List<String> morning = List.of("#6C63FF", "#00C2A8", "#FF6B6B", "#FFC145", "#8E44AD");
        private List<String> afternoon = List.of("#6C63FF", "#00C2A8", "#FF6B6B", "#FFC145", "#8E44AD");
        private List<String> evening = List.of("#6C63FF", "#00C2A8", "#FF6B6B", "#FFC145", "#8E44AD");
        private List<String> night = List.of("#6C63FF", "#00C2A8", "#FF6B6B", "#FFC145", "#8E44AD");

        public List<String> getMorning() { return morning; }
        public void setMorning(List<String> morning) { this.morning = morning; }

        public List<String> getAfternoon() { return afternoon; }
        public void setAfternoon(List<String> afternoon) { this.afternoon = afternoon; }

        public List<String> getEvening() { return evening; }
        public void setEvening(List<String> evening) { this.evening = evening; }

        public List<String> getNight() { return night; }
        public void setNight(List<String> night) { this.night = night; }

        public List<String> forRange(TimeRange range) {
            return switch (range) {
                case MORNING -> morning;
                case AFTERNOON -> afternoon;
                case EVENING -> evening;
                case NIGHT -> night;
            };
        }
    }
}
