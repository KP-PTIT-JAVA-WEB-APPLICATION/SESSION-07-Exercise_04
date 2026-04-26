package com.ptit.exercise_04.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {
    @Override
    protected Class<?> @Nullable [] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?> @Nullable [] getServletConfigClasses() {
        return new Class[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        long maxFileSize = 2 * 1024 * 1024; // 2MB
        long maxRequestSize = 2 * 1024 * 1024; // 2MB

        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                "", maxFileSize, maxRequestSize, 0
        );

        registration.setMultipartConfig(multipartConfig);
    }
}
