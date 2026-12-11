package com.demo.framework.pages;

import com.demo.framework.utils.AllureLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    // Immutable Selenium By values can be shared across parallel test instances.
    private static final By MAKE_APPOINTMENT_BUTTON = By.id("btn-make-appointment");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String baseUrl) {
        AllureLogger.step("Navigate to the CURA application");
        actions.navigate(baseUrl);
        return this;
    }

    public LoginPage clickMakeAppointment() {
        AllureLogger.step("Select Make Appointment");
        actions.click(MAKE_APPOINTMENT_BUTTON);
        return new LoginPage(driver);
    }

    @Override
    public boolean isLoaded() {
        AllureLogger.step("Verify the CURA home page is displayed");
        return actions.isVisible(MAKE_APPOINTMENT_BUTTON);
    }
}