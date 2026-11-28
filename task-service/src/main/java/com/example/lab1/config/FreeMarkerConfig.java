package com.example.lab1.config;

import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import org.springframework.context.annotation.Bean;

import java.nio.charset.StandardCharsets;

@org.springframework.context.annotation.Configuration
public class FreeMarkerConfig {

    @Bean
    public Configuration pdfFreeMarkerConfiguration() {
        Configuration configuration =
                new Configuration(Configuration.VERSION_2_3_35);

        configuration.setClassLoaderForTemplateLoading(
                getClass().getClassLoader(),
                "templates/pdf"
        );

        configuration.setDefaultEncoding(
                StandardCharsets.UTF_8.name()
        );

        configuration.setTemplateExceptionHandler(
                TemplateExceptionHandler.RETHROW_HANDLER
        );

        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);

        return configuration;
    }
}