package com.demo.framework.utils;

import io.qameta.allure.Allure;

public final class AllureLogger {
    private AllureLogger() {
    }

    public static void step(String name) {
        Allure.step(name);
    }
}