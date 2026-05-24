package com.sfframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the Salesforce Lead Creation modal and Lead detail page.
 * Story: MDP-6 — Create Lead Record in Salesforce
 * Object: Lead | Master Record Type | Lightning New Lead modal
 *
 * NOTE: All locators marked with // TODO: validate locator in your org
 */
public class LeadCreationPage extends BasePage {

    // New Lead modal fields
    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='FirstName']//input | //input[@name='firstName']")
    private WebElement firstNameInput;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='LastName']//input | //input[@name='lastName']")
    private WebElement lastNameInput;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='Company']//input | //input[@name='Company']")
    private WebElement companyInput;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='Email']//input | //input[@name='Email']")
    private WebElement emailInput;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='Phone']//input | //input[@name='Phone']")
    private WebElement phoneInput;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='LeadSource']//select | //select[@name='LeadSource']")
    private WebElement leadSourceSelect;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='Status']//select | //select[@name='Status']")
    private WebElement statusSelect;

    // TODO: validate locator in your org
    @FindBy(xpath = "//div[@data-field-name='Rating']//select | //select[@name='Rating']")
    private WebElement ratingSelect;

    // Save / Cancel buttons in modal
    // TODO: validate locator in your org
    @FindBy(css = "button[name='SaveEdit'], button[title='Save']")
    private WebElement saveButton;

    // TODO: validate locator in your org
    @FindBy(css = "button[title='Cancel'], button[name='CancelEdit']")
    private WebElement cancelButton;

    // Validation error elements
    // TODO: validate locator in your org
    private static final By FIELD_ERROR_GENERIC    = By.cssSelector("p.slds-form-error, div.errorContainer");
    private static final By LAST_NAME_ERROR        = By.xpath("//div[@data-field-name='LastName']//p[contains(@class,'slds-form-error')]");
    private static final By COMPANY_ERROR          = By.xpath("//div[@data-field-name='Company']//p[contains(@class,'slds-form-error')]");
    private static final By EMAIL_ERROR            = By.xpath("//div[@data-field-name='Email']//p[contains(@class,'slds-form-error')]");

    // New button on List View
    // TODO: validate locator in your org
    private static final By NEW_BUTTON             = By.cssSelector("a[title='New'], div[title='New'] a");

    // Toast message
    private static final By TOAST_MESSAGE          = By.cssSelector("div.toastMessage, span.toastMessage");

    // Lead detail page header
    // TODO: validate locator in your org
    private static final By LEAD_HEADER            = By.cssSelector("h1.entityNameTitle, lightning-formatted-name.slds-page-header__title");

    @Override
    public boolean isPageLoaded() {
        return isDisplayed(LEAD_HEADER) || isDisplayed(By.cssSelector("div[role='dialog']"));
    }

    // Actions

    /** Navigates to the Sales app and opens the Leads tab. */
    public void navigateToLeadsTab() {
        navigateToSalesforceApp("Sales");
        navigateToObjectTab("Leads");
        log.info("Navigated to Leads tab");
    }

    /** Clicks the New button on the Leads list view to open the New Lead modal. */
    public void clickNew() {
        click(NEW_BUTTON);
        WaitUtils.waitForModalOpen();
        log.info("New Lead modal opened");
    }

    public void enterFirstName(String firstName) {
        firstNameInput.clear();
        firstNameInput.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        lastNameInput.clear();
        lastNameInput.sendKeys(lastName);
    }

    public void enterCompany(String company) {
        companyInput.clear();
        companyInput.sendKeys(company);
    }

    public void enterEmail(String email) {
        emailInput.clear();
        emailInput.sendKeys(email);
    }

    public void enterPhone(String phone) {
        phoneInput.clear();
        phoneInput.sendKeys(phone);
    }

    /**
     * Selects a Lead Source picklist value.
     * Valid values from org: Web, Advertisement, Employee Referral, External Referral,
     * Partner, Public Relations, Seminar - Internal, Seminar - Partner,
     * Trade Show, Word of mouth, Other
     */
    public void selectLeadSource(String value) {
        selectByVisibleText(By.xpath("//div[@data-field-name='LeadSource']//select | //select[@name='LeadSource']"), value);
    }

    /**
     * Selects a Status picklist value.
     * Valid values from org: New (default), Contacted, Nurturing, Qualified, Unqualified
     */
    public void selectStatus(String value) {
        selectByVisibleText(By.xpath("//div[@data-field-name='Status']//select | //select[@name='Status']"), value);
    }

    /**
     * Selects a Rating picklist value.
     * Valid values from org: Hot, Warm, Cold
     */
    public void selectRating(String value) {
        selectByVisibleText(By.xpath("//div[@data-field-name='Rating']//select | //select[@name='Rating']"), value);
    }

    public void clickSave() {
        saveButton.click();
        log.info("Save clicked on Lead form");
    }

    public void clickCancel() {
        cancelButton.click();
        WaitUtils.waitForModalClose();
    }

    // Assertions / reads

    public String getToastText() {
        return WaitUtils.waitForToastMessage();
    }

    public boolean isNewButtonVisible() {
        return isDisplayed(NEW_BUTTON);
    }

    public boolean isLastNameErrorDisplayed() {
        return isDisplayed(LAST_NAME_ERROR);
    }

    public boolean isCompanyErrorDisplayed() {
        return isDisplayed(COMPANY_ERROR);
    }

    public boolean isEmailErrorDisplayed() {
        return isDisplayed(EMAIL_ERROR);
    }

    public String getLastNameErrorText() {
        return getText(LAST_NAME_ERROR);
    }

    public String getCompanyErrorText() {
        return getText(COMPANY_ERROR);
    }

    public String getEmailErrorText() {
        return getText(EMAIL_ERROR);
    }

    public String getStatusFieldValue() {
        return getFieldValue("Lead Status");
    }

    public String getLeadSourceFieldValue() {
        return getFieldValue("Lead Source");
    }

    public String getRatingFieldValue() {
        return getFieldValue("Rating");
    }

    public String getCompanyFieldValue() {
        return getFieldValue("Company");
    }

    public String getEmailFieldValue() {
        return getFieldValue("Email");
    }

    public String getPhoneFieldValue() {
        return getFieldValue("Phone");
    }

    public boolean isModalOpen() {
        return isDisplayed(By.cssSelector("div[role='dialog']"));
    }

    public boolean isOnLeadDetailPage() {
        return driver.getCurrentUrl().matches(".*/r/Lead/[a-zA-Z0-9]{18}/view.*");
    }
}
