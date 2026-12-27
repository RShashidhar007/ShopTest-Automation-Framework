package com.shoptest.reporting;

import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Steps {
    private static final Logger LOG = LoggerFactory.getLogger(Steps.class);

    private Steps() {}

    public static void run(String action, Runnable operation) {
        LOG.info("{}", action);
        Allure.step(action, operation::run);
    }
}
