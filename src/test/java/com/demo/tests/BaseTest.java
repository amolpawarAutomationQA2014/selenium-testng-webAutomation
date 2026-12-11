package com.demo.tests;

import com.demo.framework.driver.DriverFactory;
import com.demo.framework.driver.DriverManager;
import com.demo.framework.utils.FrameworkConfig;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;

public abstract class BaseTest {
    protected String baseUrl;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        this.baseUrl = FrameworkConfig.getEnvironmentValue("baseUrl");
        WebDriver driver = DriverFactory.createDriver();
        DriverManager.getInstance().setDriver(driver);
    }

    protected WebDriver driver() {
        return DriverManager.getInstance().getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (DriverManager.getInstance().hasDriver()) {
            DriverManager.getInstance().quitDriver();
        }
    }
}