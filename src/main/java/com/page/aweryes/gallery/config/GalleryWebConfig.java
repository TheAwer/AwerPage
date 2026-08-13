package com.page.aweryes.gallery.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class GalleryWebConfig implements WebMvcConfigurer {

    private final GalleryApiKeyInterceptor apiKeyInterceptor;
    private final String basePath;

    public GalleryWebConfig(GalleryApiKeyInterceptor apiKeyInterceptor,
                            @Value("${storage.base-path}") String basePath) {
        this.apiKeyInterceptor = apiKeyInterceptor;
        this.basePath = basePath;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(apiKeyInterceptor).addPathPatterns("/api/gallery/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + basePath.replaceAll("/+$", "") + "/gallery/";
        registry.addResourceHandler("/gallery/images/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}