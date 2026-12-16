
package com.svi.config;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebListener
public class ContextInitializer implements ServletContextListener {

    private static final Logger LOG =
            Logger.getLogger(ContextInitializer.class.getName());

    private AppConfig config;

    @Override
    public void contextInitialized(ServletContextEvent event) {

        config = AppConfig.load(
                key -> event.getServletContext().getInitParameter(key)
        );

        Path records = config.getHistoryPath();

        try {
            Files.createDirectories(records);

            if (!Files.isWritable(records)) {
                LOG.log(Level.SEVERE,
                        "The records folder is not writable: {0}", records);
            }

        } catch (IOException | RuntimeException e) {
            LOG.log(Level.SEVERE,
                    "Could not create the records folder: " + records, e);
        }

        LOG.log(Level.INFO,
                "Tic Tac Toe service started. Records folder: {0}", records);

        LOG.log(Level.INFO,
                "CORS allowed origins: {0}", config.getAllowedOrigins());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        LOG.info("Tic Tac Toe service stopped.");
    }
}
