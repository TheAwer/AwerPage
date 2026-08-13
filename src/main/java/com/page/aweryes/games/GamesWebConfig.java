package com.page.aweryes.games.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class GamesWebConfig implements WebMvcConfigurer {

    private final GamesApiKeyInterceptor apiKeyInterceptor;
    private final String basePath;

    public GamesWebConfig(GamesApiKeyInterceptor apiKeyInterceptor,
                           @Value("${storage.base-path}") String basePath) {
        this.apiKeyInterceptor = apiKeyInterceptor;
        this.basePath = basePath;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path base = Paths.get(basePath).toAbsolutePath().normalize();

        // Portadas de los juegos (imágenes públicas)
        registry.addResourceHandler("/games-assets/covers/**")
                .addResourceLocations("file:" + base.resolve("games-covers") + "/");

        // Builds HTML5 descomprimidos: /play/{slug}/index.html, /play/{slug}/*.js, etc.
        registry.addResourceHandler("/play/**")
                .addResourceLocations("file:" + base.resolve("games-html5") + "/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(apiKeyInterceptor)
                .addPathPatterns("/api/games/**");
    }
}
