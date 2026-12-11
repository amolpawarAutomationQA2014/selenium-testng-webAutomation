package com.demo.framework.driver;

import org.openqa.selenium.WebDriver;

public final class DriverManager {
    // Singleton owns driver lifecycle; ThreadLocal keeps browser sessions isolated per TestNG worker.
    private static DriverManager instance;
    private final ThreadLocal<WebDriver> drivers = new ThreadLocal<>();

    private DriverManager() {
    }

    public static synchronized DriverManager getInstance() {
        if (instance == null) {
            instance = new DriverManager();
        }
        return instance;
    }

    public void setDriver(WebDriver driver) {
        drivers.set(driver);
    }

    public WebDriver getDriver() {
        WebDriver driver = drivers.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver is bound to this test thread");
        }
        return driver;
    }

    public boolean hasDriver() {
        return drivers.get() != null;
    }

    public void quitDriver() {
        WebDriver driver = drivers.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            drivers.remove();
        }
    }
}