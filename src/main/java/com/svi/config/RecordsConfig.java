package com.svi.config;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.servlet.ServletContext;
import java.nio.file.Path;
import java.nio.file.Paths;


@ApplicationScoped
public class RecordsConfig {

    static final String PARAM = "records.path";
    static final String DEFAULT = "records";

    @Inject
    private ServletContext servletContext;

    private Path recordsPath;

    @PostConstruct
    void init() {
        String configured = System.getProperty(PARAM);
        if (configured == null || configured.trim().isEmpty()) {
            configured = servletContext.getInitParameter(PARAM);
        }
        if (configured == null || configured.trim().isEmpty()) {
            configured = DEFAULT;
        }
        Path path = Paths.get(configured.trim());
        if (!path.isAbsolute()) {
            String base = System.getProperty("com.sun.aas.instanceRoot", System.getProperty("user.dir"));
            path = Paths.get(base).resolve(path);
        }
        this.recordsPath = path.normalize();
    }

    public Path getRecordsPath() {
        return recordsPath;
    }
}
