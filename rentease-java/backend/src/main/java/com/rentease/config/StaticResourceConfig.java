package com.rentease.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * PropertyService writes image URLs as "/uploads/properties/{filename}" and stores the
 * actual files under the "uploads/properties" folder relative to the app's working
 * directory. Without this handler those URLs 404 - nothing else in the app maps that
 * URL prefix to the physical files on disk.
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
