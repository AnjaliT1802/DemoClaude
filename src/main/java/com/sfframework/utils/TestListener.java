package com.sfframework.utils;

import com.sfframework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.*;

public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ISuite suite) {
        log.info("========================================");
        log.info("  STARTING SUITE: {}", suite.getName());
        log.info("  SF Org: {}", ConfigManager.getBaseUrl());
        log.info("========================================");
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("========================================");
        log.info("  FINISHED SUITE: {}", suite.getName());
        log.info("========================================");
        ExtentReportManager.flushReports();
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("▶ Starting: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✅ PASS: {}", result.getMethod().getMethodName());
        ExtentReportManager.logPass("Test passed: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("❌ FAIL: {} — {}", result.getMethod().getMethodName(), result.getThrowable().getMessage());

        String screenshotPath = "";
        if (DriverManager.isDriverInitialized()) {
            screenshotPath = ScreenshotUtils.captureScreenshot(result.getMethod().getMethodName());
        }

        ExtentReportManager.logFail("Test FAILED: " + result.getMethod().getMethodName()
                + "\nException: " + result.getThrowable().getMessage()
                + "\nSF Org: " + ConfigManager.getBaseUrl());

        if (!screenshotPath.isEmpty()) {
            log.error("Screenshot saved: {}", screenshotPath);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() != null ? result.getThrowable().getMessage() : "No reason provided";
        log.warn("⏭ SKIP: {} — {}", result.getMethod().getMethodName(), reason);
        ExtentReportManager.logSkip("Test skipped. Reason: " + reason);
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("--------------------------------------------");
        log.info("Test Run Summary — {}:", context.getName());
        log.info("  Passed  : {}", context.getPassedTests().size());
        log.info("  Failed  : {}", context.getFailedTests().size());
        log.info("  Skipped : {}", context.getSkippedTests().size());
        log.info("--------------------------------------------");
    }
}
