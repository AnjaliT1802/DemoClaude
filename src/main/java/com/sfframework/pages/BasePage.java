package com.sfframework.pages;

import com.sfframework.config.ConfigManager;
import com.sfframework.utils.DriverManager;
import com.sfframework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.getExplicitWait()));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    public abstract boolean isPageLoaded();

    // Navigation
    protected void navigateTo(String url)     { driver.get(url); }
    protected String getCurrentUrl()          { return driver.getCurrentUrl(); }
    protected String getPageTitle()           { return driver.getTitle(); }

    // Click
    protected void click(By locator)          { WaitUtils.waitForClickable(locator).click(); }
    protected void click(WebElement element)  { element.click(); }
    protected void clickWithJS(By locator) {
        WebElement el = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    // Type
    protected void type(By locator, String text)         { WaitUtils.waitForVisible(locator).sendKeys(text); }
    protected void clearAndType(By locator, String text) {
        WebElement el = WaitUtils.waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }
    protected void typeSlowly(By locator, String text) {
        WebElement el = WaitUtils.waitForVisible(locator);
        el.clear();
        for (char c : text.toCharArray()) {
            el.sendKeys(String.valueOf(c));
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        }
    }

    // Read
    protected String getText(By locator)                    { return WaitUtils.waitForVisible(locator).getText(); }
    protected String getAttribute(By locator, String attr)  { return driver.findElement(locator).getAttribute(attr); }

    // State
    protected boolean isDisplayed(By locator) {
        try { return driver.findElement(locator).isDisplayed(); } catch (NoSuchElementException e) { return false; }
    }
    protected boolean isEnabled(By locator)  { return driver.findElement(locator).isEnabled(); }
    protected boolean isSelected(By locator) { return driver.findElement(locator).isSelected(); }

    // Select
    protected void selectByVisibleText(By locator, String text) { new Select(driver.findElement(locator)).selectByVisibleText(text); }
    protected void selectByValue(By locator, String value)      { new Select(driver.findElement(locator)).selectByValue(value); }
    protected void selectByIndex(By locator, int index)         { new Select(driver.findElement(locator)).selectByIndex(index); }
    protected String getSelectedOption(By locator)              { return new Select(driver.findElement(locator)).getFirstSelectedOption().getText(); }

    // Scroll
    protected void scrollToElement(By locator) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", driver.findElement(locator));
    }

    // Lists
    protected List<String> getAllTexts(By locator) {
        List<String> texts = new ArrayList<>();
        driver.findElements(locator).forEach(el -> texts.add(el.getText()));
        return texts;
    }
    protected int getElementCount(By locator) { return driver.findElements(locator).size(); }

    // JS
    protected Object executeScript(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    // Salesforce Lightning helpers

    protected void openAppLauncher() {
        click(By.cssSelector("div.slds-icon-waffle, button[title='App Launcher']"));
        WaitUtils.waitForVisible(By.cssSelector("div.appLauncher, div.slds-app-launcher__content"), 15);
    }

    protected void navigateToSalesforceApp(String appName) {
        openAppLauncher();
        By searchBox = By.cssSelector("input[placeholder='Search apps and items...'], lightning-input.search-box input");
        clearAndType(searchBox, appName);
        By appLink = By.xpath("//p[@class='slds-truncate' and normalize-space()='" + appName + "']"
                + " | //a[.//p[normalize-space()='" + appName + "']]");
        click(appLink);
        WaitUtils.waitForLightningPageLoad();
    }

    protected void navigateToObjectTab(String objectLabel) {
        By tab = By.xpath("//one-app-nav-bar-item-root[.//span[@title='" + objectLabel + "']]"
                + " | //a[@title='" + objectLabel + "']");
        click(tab);
        WaitUtils.waitForLightningPageLoad();
    }

    protected void clickNewButton() {
        click(By.cssSelector("a[title='New'], button[title='New'], div[title='New'] a"));
        WaitUtils.waitForModalOpen();
    }

    protected void selectRecordType(String recordTypeName) {
        By rtOption = By.xpath("//span[@class='slds-radio_faux' and ../following-sibling::label[normalize-space()='"
                + recordTypeName + "']] | //input[@type='radio'][@value='" + recordTypeName + "']");
        click(rtOption);
        click(By.cssSelector("button[name='next'], button[title='Next']"));
    }

    protected void saveRecord() {
        click(By.cssSelector("button[name='SaveEdit'], button[title='Save']"));
        WaitUtils.waitForRecordSaved();
    }

    protected String getToastMessage() {
        return WaitUtils.waitForToastMessage();
    }

    protected String getFieldValue(String fieldLabel) {
        By valueLocator = By.xpath(
                "//div[contains(@class,'slds-form-element')]"
                + "[.//span[@class='slds-form-element__label' and normalize-space()='" + fieldLabel + "']]"
                + "//div[contains(@class,'slds-form-element__control')]//span[@class='uiOutputText'] "
                + "| //lightning-output-field[@data-field='" + fieldLabel + "']");
        return getText(valueLocator);
    }

    protected void editField(String fieldLabel, String value) {
        By inlineEdit = By.xpath("//div[contains(@class,'slds-form-element')]"
                + "[.//span[@class='slds-form-element__label' and normalize-space()='" + fieldLabel + "']]"
                + "//button[contains(@class,'slds-button_icon-border-filled')]");
        click(inlineEdit);
        By input = By.xpath("//div[contains(@class,'slds-form-element')]"
                + "[.//span[@class='slds-form-element__label' and normalize-space()='" + fieldLabel + "']]//input");
        clearAndType(input, value);
    }

    protected void clickQuickAction(String actionLabel) {
        By action = By.xpath("//a[@title='" + actionLabel + "'] | //button[@title='" + actionLabel + "']");
        click(action);
    }

    protected void clickRelatedListButton(String relatedListTitle, String buttonLabel) {
        By btn = By.xpath("//article[.//span[@title='" + relatedListTitle + "']]"
                + "//a[@title='" + buttonLabel + "'] | //article[.//span[@title='" + relatedListTitle + "']]"
                + "//button[@title='" + buttonLabel + "']");
        click(btn);
    }

    protected int getRelatedListCount(String relatedListTitle) {
        By rows = By.xpath("//article[.//span[@title='" + relatedListTitle + "']]//tbody/tr");
        return getElementCount(rows);
    }

    protected String getValidationErrorMessage(String fieldLabel) {
        By errorLocator = By.xpath(
                "//div[contains(@class,'slds-form-element')]"
                + "[.//label[normalize-space()='" + fieldLabel + "'] or .//span[@class='slds-form-element__label' and normalize-space()='" + fieldLabel + "']]"
                + "//p[contains(@class,'slds-form-error')] | //p[@class='help-block error']");
        return getText(errorLocator);
    }

    protected String getLightningErrorBannerText() {
        By banner = By.cssSelector("div.errorContainer, div[class*='errorContainer']");
        return getText(banner);
    }

    protected void acceptFlowScreen() {
        By btn = By.cssSelector("button[class*='slds-button'][name='Next'], button[class*='slds-button'][name='Finish']");
        click(btn);
        WaitUtils.waitForLightningPageLoad();
    }

    protected void setFlowInputField(String fieldLabel, String value) {
        WebElement input = WaitUtils.waitForFlowScreenElement(fieldLabel);
        input.clear();
        input.sendKeys(value);
    }
}
