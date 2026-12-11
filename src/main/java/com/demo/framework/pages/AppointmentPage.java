package com.demo.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.demo.framework.utils.AllureLogger;
import com.demo.framework.utils.StringUtils;

public class AppointmentPage extends BasePage {
    // By locators are immutable values; sharing them is safe. Do not store WebElement instances statically.
    private static final By HEADING = By.tagName("h2");

    public AppointmentPage(WebDriver driver) {
        super(driver);
    }

    public String getHeading() {
        AllureLogger.step("Read the appointment page heading");
        return actions.getText(HEADING);
    }

    public boolean hasAppointmentHeading() {
        AllureLogger.step("Verify the appointment page heading");
        return getHeading().contains(StringUtils.MAKE_APPOINTMENT_HEADING);
    }

    @Override
    public boolean isLoaded() {
        AllureLogger.step("Verify the appointment page is displayed");
        return actions.isVisible(HEADING);
    }
}