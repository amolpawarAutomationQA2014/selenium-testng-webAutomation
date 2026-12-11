package com.demo.framework.retry;

import com.demo.framework.utils.FrameworkConfig;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {
    // TestNG creates this interface implementation for each test method via RetryTransformer.
    private int retryCount;

    @Override
    public synchronized boolean retry(ITestResult result) {
        if (retryCount >= FrameworkConfig.getIntSetting("max.retries")) {
            return false;
        }
        retryCount++;
        return true;
    }
}