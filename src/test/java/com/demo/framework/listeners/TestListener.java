package com.demo.framework.listeners;

import com.demo.framework.driver.DriverManager;
import com.demo.framework.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

// TestNG calls this interface implementation per test outcome; driver lookup remains worker-thread local.
public class TestListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        DriverManager manager = DriverManager.getInstance();
        if (!manager.hasDriver()) {
            return;
        }
        try {
            byte[] screenshot = ScreenshotUtils.capture(manager.getDriver(), result.getName());
            Allure.addAttachment("Failure screenshot", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception exception) {
            Allure.addAttachment("Screenshot capture error", exception.getMessage());
        }
    }
}