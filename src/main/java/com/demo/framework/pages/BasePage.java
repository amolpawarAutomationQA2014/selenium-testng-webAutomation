package com.demo.framework.pages;

import com.demo.framework.actions.WebActions;
import com.demo.framework.utils.FrameworkConfig;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebActions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.actions = new WebActions(driver, FrameworkConfig.getExplicitWait());
    }

    public abstract boolean isLoaded();
}