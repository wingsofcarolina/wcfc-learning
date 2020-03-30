package org.wcfc.learning.healthcheck;

import com.codahale.metrics.health.HealthCheck;

public class MinimalHealthCheck extends HealthCheck {

    public MinimalHealthCheck() {
    }

    @Override
    protected Result check() throws Exception {
        return Result.healthy();
    }
}
