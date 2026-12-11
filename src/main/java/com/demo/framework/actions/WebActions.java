package com.demo.framework.actions;

import com.demo.framework.utils.FrameworkConfig;
import com.demo.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.Select;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class WebActions {
    private final WebDriver driver;
    private final WaitUtils waitUtils;

    public WebActions(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver, timeout);
    }

    public void navigate(String url) {
        driver.get(url);
    }

    public void click(By locator) {
        waitUtils.waitForClickable(locator).click();
    }

    public void type(By locator, String text) {
        WebElement element = waitUtils.waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    public String getText(By locator) {
        return waitUtils.waitForVisible(locator).getText().trim();
    }

    public boolean isVisible(By locator) {
        try {
            return waitForVisibleExplicit(locator).isDisplayed();
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public WebElement waitForVisibleExplicit(By locator) {
        return waitUtils.waitForVisible(locator);
    }

    public WebElement waitForVisibleFluent(By locator) {
        return waitUtils.waitForVisibleFluently(locator);
    }

    public WebElement findWithImplicitWait(By locator) {
        return driver.findElement(locator);
    }

    public void selectDropdownValue(By locator, String value) {
        new Select(waitUtils.waitForClickable(locator)).selectByValue(value);
    }

    public void selectDropdownByVisibleText(By locator, String visibleText) {
        new Select(waitUtils.waitForClickable(locator)).selectByVisibleText(visibleText);
    }

    public void clickOnFrameElement(By frameLocator, By elementLocator) {
        try {
            waitUtils.waitForFrameAndSwitchTo(frameLocator);
            click(elementLocator);
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    public void uploadFileUsingAutoIt(String filename) throws IOException {
        if (!System.getProperty("os.name", "").toLowerCase().contains("windows")) {
            throw new UnsupportedOperationException("AutoIt file upload is supported only on Windows");
        }

        Path testDataDirectory = Path.of("src", "test", "resources", "testData");
        Path file = Path.of(filename);
        if (!file.isAbsolute()) {
            file = testDataDirectory.resolve(filename).normalize();
        }
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Upload file does not exist: " + file.toAbsolutePath());
        }

        String executable = FrameworkConfig.getSetting("autoit.executable");
        Path autoItScript = Path.of("src", "test", "resources", "autoit", "uploadFile.au3");
        if (!Files.isRegularFile(autoItScript)) {
            throw new IllegalStateException("AutoIt script does not exist: " + autoItScript.toAbsolutePath());
        }
        Process process = new ProcessBuilder(executable, autoItScript.toString(), file.toAbsolutePath().toString())
                .redirectErrorStream(true)
                .start();
        try {
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("AutoIt upload timed out waiting for the file dialog");
            }
            if (process.exitValue() != 0) {
                throw new IllegalStateException("AutoIt upload failed with exit code " + process.exitValue());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AutoIt upload was interrupted", exception);
        }
    }
}