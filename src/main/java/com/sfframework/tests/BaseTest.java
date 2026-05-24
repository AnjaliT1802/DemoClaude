package com.sfframework.tests;

import com.sfframework.config.ConfigManager;
import com.sfframework.utils.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ExtentReportManager.initReports();
        ScreenshotUtils.createScreenshotDirectory();
        log.info("========================================");
        log.info("  SF Framework Suite Initialised");
        log.info("  Org: {}", ConfigManager.getBaseUrl());
        log.info("========================================");
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentReportManager.flushReports();
    }

    @BeforeClass(alwaysRun = true)
    public void beforeClass() {
        log.info("--- Starting test class: {} | SF Org: {} ---",
                this.getClass().getSimpleName(), ConfigManager.getBaseUrl());
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod(ITestResult result) {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
        String methodName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentReportManager.createTest(methodName, description);
        driver.get(ConfigManager.getBaseUrl());
        // Salesforce Lightning needs time to fully initialise after navigation
        WaitUtils.waitForLightningPageLoad();
        log.info("▶ Test started: {}", methodName);
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        int status = result.getStatus();
        if (status == ITestResult.FAILURE) {
            captureAndAttachScreenshot(result.getMethod().getMethodName());
            ExtentReportManager.logFail("FAILED: " + result.getThrowable().getMessage());
        } else if (status == ITestResult.SKIP) {
            String reason = result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown";
            ExtentReportManager.logSkip("SKIPPED: " + reason);
        } else {
            ExtentReportManager.logPass("PASSED");
        }
        DriverManager.quitDriver();
        ExtentReportManager.removeTest();
    }

    // Step logging helpers

    protected void step(String description) {
        log.info("  STEP: {}", description);
        ExtentReportManager.logInfo("Step: " + description);
    }

    protected void verify(String description) {
        log.info("  VERIFY: {}", description);
        ExtentReportManager.logInfo("Verify: " + description);
    }

    protected void captureAndAttachScreenshot(String testName) {
        ScreenshotUtils.captureScreenshot(testName);
    }

    // Salesforce-specific helpers

    protected void loginAsSalesforceUser(String username, String password) {
        driver.get(ConfigManager.getSfLoginUrl());
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("Login")).click();
        WaitUtils.waitForLightningPageLoad();
        log.info("Logged in as: {}", username);
    }

    protected void loginWithProfile(String profileName) {
        Properties testUsers = loadTestUsers();
        String username = testUsers.getProperty("profile." + profileName + ".username");
        String password = resolveEnvOrProperty(testUsers.getProperty("profile." + profileName + ".password"));
        if (username == null) {
            throw new IllegalArgumentException("No test user configured for profile: " + profileName);
        }
        loginAsSalesforceUser(username, password);
    }

    protected String createTestRecord(String objectApiName, Map<String, Object> fields) {
        return SalesforceApiUtils.createRecord(objectApiName, fields);
    }

    protected void deleteTestRecord(String objectApiName, String recordId) {
        if (recordId != null && !recordId.isEmpty()) {
            SalesforceApiUtils.deleteRecord(objectApiName, recordId);
        }
    }

    protected void navigateToRecord(String objectApiName, String recordId) {
        String url = ConfigManager.getBaseUrl() + "/lightning/r/" + objectApiName + "/" + recordId + "/view";
        driver.get(url);
        WaitUtils.waitForLightningPageLoad();
    }

    private Properties loadTestUsers() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("test-users.properties")) {
            if (is != null) props.load(is);
        } catch (IOException e) {
            log.warn("Could not load test-users.properties: {}", e.getMessage());
        }
        return props;
    }

    private String resolveEnvOrProperty(String value) {
        if (value == null) return "";
        if (value.startsWith("${") && value.endsWith("}")) {
            String envKey = value.substring(2, value.length() - 1);
            String envVal = System.getenv(envKey);
            return envVal != null ? envVal : "";
        }
        return value;
    }
}
