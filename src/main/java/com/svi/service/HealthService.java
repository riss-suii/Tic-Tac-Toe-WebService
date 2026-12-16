package com.svi.service;

import com.svi.config.AppConfig;
import com.svi.utils.FlatFileUtil;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class HealthService {
    private final AppConfig config;

    @Inject
    public HealthService(AppConfig config) {
        this.config = config;
    }

    /** Required by CDI to create the client proxy. */
    protected HealthService() {
        this.config = null;
    }

    public boolean isUp() {
        return FlatFileUtil.isWritable(config.getHistoryPath());
    }
}
