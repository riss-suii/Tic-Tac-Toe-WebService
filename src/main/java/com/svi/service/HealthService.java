package com.svi.service;

import com.svi.config.AppConfig;
import com.svi.utils.FlatFileUtil;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class HealthService {
    @Inject
    private AppConfig config;

    public boolean isUp() {
        return FlatFileUtil.isWritable(config.getHistoryPath());
    }
}
