package com.svi.service.impl;

import com.svi.config.AppConfig;
import com.svi.service.HealthService;
import com.svi.utils.FlatFileUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class HealthServiceImpl implements HealthService {
    private final AppConfig config;

    @Inject
    public HealthServiceImpl(AppConfig config) {
        this.config = config;
    }

    protected HealthServiceImpl() {
        this.config = null;
    }

    @Override
    public boolean isUp() {
        return FlatFileUtil.isWritable(config.getHistoryPath());
    }
}
