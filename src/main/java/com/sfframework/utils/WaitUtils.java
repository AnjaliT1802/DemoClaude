package com.sfframework.utils;

import com.sfframework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final int DEFAULT_TIMEOUT = 30;
    private static final int DEFAULT_POLLING_MS = 500;

    private WaitUtils() {}

    private static WebDriver driver() {
        return DriverManager.getDriver();
    }

    private static WebDriverWait wait(int timeoutSeconds) {
        return new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds));
    }

    public static WebElement waitForVisible(By locator) {
        return wait(DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisible(By locator, int timeoutSeconds) {
        return wait(timeoutSeconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(By locator) {
        return wait(DEFAULT_TIMEOUT).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForClickable(By locator, int timeoutSeconds) {
        return wait(timeoutSeconds).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForInvisible(By locator, int timeoutSeconds) {
        return wait(timeoutSeconds).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean waitForUrlContains(String urlFragment, int timeoutSeconds) {
        return wait(timeoutSeconds).until(ExpectedConditions.urlContains(urlFragment));
    }

    public static WebElement fluentWaitForElement(By locator) {
        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver())
                .withTimeout(Duration.ofSeconds(DEFAULT_TIMEOUT))
                .pollingEvery(Duration.ofMillis(DEFAULT_POLLING_MS))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return fluentWait.until(d -> d.findElement(locator));
    }

    // Salesforce-specific waits

    public static void waitForLightningPageLoad() {
        wait(ConfigManager.getPageLoadTimeout()).until(driver -> {
            String state = (String) ((JavascriptExecutor) driver)
                    .executeScript("return document.readyState");
            if (!"complete".equals(state)) return false;
            // Check absence of Salesforce spinner
            return driver.findElements(By.cssSelector("lightning-spinner, div.slds-spinner_container")).isEmpty();
        });
    }

    public static String waitForToastMessage() {
        By toastLocator = By.cssSelector("div.toastMessage");
        WebElement toast = wait(ConfigManager.getToastWait())
                .until(ExpectedConditions.visibilityOfElementLocated(toastLocator));
        return toast.getText();
    }

    public static void waitForToastToDisappear() {
        waitForInvisible(By.cssSelector("div.toastMessage"), ConfigManager.getToastWait() * 2);
    }

    public static WebElement waitForFlowScreenElement(String fieldLabel) {
        By locator = By.xpath("//label[normalize-space()='" + fieldLabel + "']/following-sibling::*[1]");
        return wait(DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static void waitForRecordSaved() {
        // Waits for the record detail URL pattern /r/{Object}/{id}/view
        wait(DEFAULT_TIMEOUT).until(ExpectedConditions.urlMatches(".*/r/[^/]+/[a-zA-Z0-9]{18}/view.*"));
    }

    public static void waitForModalOpen() {
        wait(DEFAULT_TIMEOUT).until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div[role='dialog']")));
    }

    public static void waitForModalClose() {
        waitForInvisible(By.cssSelector("div[role='dialog']"), DEFAULT_TIMEOUT);
    }
}
