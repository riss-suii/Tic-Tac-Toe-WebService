package com.svi.config;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.logging.Logger;

@WebListener
public class ContextInitializer implements ServletContextListener {

    private static final Logger LOG =
            Logger.getLogger(ContextInitializer.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        ServletContext context = sce.getServletContext();

        context.setAttribute("startupTime", System.currentTimeMillis());

        LOG.info("Application initialized.");
        LOG.info("Records folder configuration: "
                + context.getInitParameter("records.path"));
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOG.info("Application shutting down.");
    }
}