package com.sfframework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.sfframework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() {}

    public static synchronized void initReports() {
        if (extentReports != null) return;

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportDir = ConfigManager.getProperty("report.dir", "target/extent-reports");
        new File(reportDir).mkdirs();
        String reportPath = reportDir + File.separator + "SF_TestReport_" + timestamp + ".html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle("Salesforce Automation Report");
        sparkReporter.config().setReportName("MDP-6 — Create Lead Record");
        sparkReporter.config().setEncoding("UTF-8");

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Environment", ConfigManager.getEnvironment());
        extentReports.setSystemInfo("Browser", ConfigManager.getBrowser());
        extentReports.setSystemInfo("SF Org URL", ConfigManager.getBaseUrl());
        extentReports.setSystemInfo("OS", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));

        log.info("ExtentReports initialised: {}", reportPath);
    }

    public static ExtentTest createTest(String name, String description) {
        ExtentTest test = extentReports.createTest(name, description);
        testThreadLocal.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return testThreadLocal.get();
    }

    public static void logPass(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.pass(message);
    }

    public static void logFail(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) {
            String base64 = ScreenshotUtils.captureBase64Screenshot();
            if (!base64.isEmpty()) {
                test.fail(message, MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            } else {
                test.fail(message);
            }
        }
    }

    public static void logInfo(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.info(message);
    }

    public static void logSkip(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.skip(message);
    }

    public static void logWarning(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.warning(message);
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("ExtentReports flushed");
        }
    }

    public static void removeTest() {
        testThreadLocal.remove();
    }
}
