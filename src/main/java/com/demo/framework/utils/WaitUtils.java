package com.demo.framework.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public final class WaitUtils {
    private final WebDriver driver;
    private final WebDriverWait explicitWait;
    private final Duration fluentTimeout;
    private final Duration pollingInterval;

    public WaitUtils(WebDriver driver, Duration explicitTimeout) {
        this.driver = driver;
        this.explicitWait = new WebDriverWait(driver, explicitTimeout);
        this.fluentTimeout = FrameworkConfig.getFluentWait();
        this.pollingInterval = FrameworkConfig.getPollingInterval();
    }

    public WebElement waitForClickable(By locator) {
        return explicitWait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForVisible(By locator) {
        return explicitWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisibleFluently(By locator) {
        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(fluentTimeout)
                .pollingEvery(pollingInterval)
                .ignoring(NoSuchElementException.class);
        return fluentWait.until(currentDriver -> {
            WebElement element = currentDriver.findElement(locator);
            return element.isDisplayed() ? element : null;
        });
    }

    public WebDriver waitForFrameAndSwitchTo(By frameLocator) {
        return explicitWait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }
}