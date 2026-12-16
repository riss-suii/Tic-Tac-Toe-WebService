package com.svi.config;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Singleton;
import javax.servlet.ServletContext;

@ApplicationScoped
public class ConfigProducer {

    @Produces
    @Singleton
    public AppConfig appConfig(ServletContext servletContext) {
        return AppConfig.load(servletContext::getInitParameter);
    }
}
