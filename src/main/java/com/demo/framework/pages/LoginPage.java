package com.demo.framework.pages;

import com.demo.framework.utils.AllureLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    // Immutable Selenium By values can be shared across parallel test instances.
    private static final By LOGIN_FORM = By.id("login");
    private static final By USERNAME = By.id("txt-username");
    private static final By PASSWORD = By.id("txt-password");
    private static final By LOGIN_BUTTON = By.id("btn-login");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public AppointmentPage login(String username, String password) {
        AllureLogger.step("Log in with configured test credentials");
        AllureLogger.step("Enter username");
        actions.type(USERNAME, username);
        AllureLogger.step("Enter password");
        actions.type(PASSWORD, password);
        AllureLogger.step("Submit the login form");
        actions.click(LOGIN_BUTTON);
        return new AppointmentPage(driver);
    }

    @Override
    public boolean isLoaded() {
        AllureLogger.step("Verify the login form is displayed");
        return actions.isVisible(LOGIN_FORM);
    }
}