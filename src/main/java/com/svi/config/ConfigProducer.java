package com.svi.config;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.servlet.ServletContext;

@ApplicationScoped
public class ConfigProducer {

    @Inject
    private ServletContext servletContext;

    @Produces
    @Singleton
    public AppConfig appConfig() {
        return AppConfig.load(servletContext::getInitParameter);
    }
}
