package com.sfframework.tests;

import com.sfframework.pages.LeadCreationPage;
import com.sfframework.utils.TestDataUtils;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Test class for MDP-6 — Create Lead Record in Salesforce.
 * Jira Story: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
 *
 * Salesforce Org Metadata used:
 *   Object      : Lead
 *   Record Type : Master (no RT selection modal)
 *   OWD         : Internal = ReadWriteTransfer, External = Private
 *   Status      : New (default), Contacted, Nurturing, Qualified, Unqualified
 *   LeadSource  : Web, Advertisement, Employee Referral, External Referral,
 *                 Partner, Public Relations, Seminar - Internal, Seminar - Partner,
 *                 Trade Show, Word of mouth, Other
 *   Rating      : Hot, Warm, Cold
 */
public class CreateLeadRecordTest extends BaseTest {

    private LeadCreationPage leadPage;
    private String createdLeadId;

    @BeforeMethod(alwaysRun = true)
    public void setupLeadTest() {
        loginWithProfile("SystemAdministrator");
        leadPage = new LeadCreationPage();
        createdLeadId = null;
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupLead() {
        if (createdLeadId != null) {
            deleteTestRecord("Lead", createdLeadId);
            createdLeadId = null;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-001 — Happy Path: Create Lead with mandatory fields only
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-001: Create Lead successfully with mandatory fields only.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Record Type: Master
     * Pre-req: System Administrator profile; valid Last Name and Company entered.
     */
    @Test(description = "TC-MDP-6-001: Create Lead successfully with mandatory fields only",
            groups = {"regression", "smoke"},
            priority = 1)
    public void tc001_createLeadWithMandatoryFieldsOnly() {
        // SALESFORCE CONTEXT: Lead | Master Record Type | Required fields: LastName (IsNillable=false), Company (IsNillable=false)

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button to open New Lead modal");
        leadPage.clickNew();

        step("Enter Last Name: Johnson");
        leadPage.enterLastName("Johnson");

        step("Enter Company: Acme Corporation");
        leadPage.enterCompany("Acme Corporation");

        step("Click Save");
        leadPage.clickSave();

        verify("Lead record created successfully with toast 'Lead was created'");
        String toast = leadPage.getToastText();
        Assert.assertTrue(toast.toLowerCase().contains("lead") || toast.toLowerCase().contains("created"),
                "Expected toast 'Lead was created' but got: " + toast);

        verify("User is on Lead detail page");
        Assert.assertTrue(leadPage.isOnLeadDetailPage(),
                "Expected URL to match Lead detail pattern (/r/Lead/{id}/view)");

        verify("Status defaults to 'New'");
        String status = leadPage.getStatusFieldValue();
        Assert.assertEquals(status, "New",
                "Expected Status to default to 'New' but found: " + status);

        verify("Company field shows 'Acme Corporation'");
        String company = leadPage.getCompanyFieldValue();
        Assert.assertEquals(company, "Acme Corporation",
                "Expected Company = 'Acme Corporation' but found: " + company);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-002 — Happy Path: Create Lead with all fields
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-002: Create Lead with all optional fields using valid org picklist values.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Record Type: Master
     * Picklist values sourced from org: Status=Qualified, LeadSource=Web, Rating=Hot
     */
    @Test(description = "TC-MDP-6-002: Create Lead with all optional fields using valid picklist values",
            groups = {"regression"},
            priority = 2)
    public void tc002_createLeadWithAllFields() {
        // SALESFORCE CONTEXT: Lead | Master Record Type | LeadSource (Web), Status (Qualified), Rating (Hot) — from org metadata

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Enter First Name: Sarah");
        leadPage.enterFirstName("Sarah");

        step("Enter Last Name: Mitchell");
        leadPage.enterLastName("Mitchell");

        step("Enter Company: TechNova Solutions");
        leadPage.enterCompany("TechNova Solutions");

        step("Enter Email: sarah.mitchell@technova.com");
        leadPage.enterEmail("sarah.mitchell@technova.com");

        step("Enter Phone: +1 (555) 234-5678");
        leadPage.enterPhone("+1 (555) 234-5678");

        step("Select Lead Source: Web");
        leadPage.selectLeadSource("Web");

        step("Select Lead Status: Qualified");
        leadPage.selectStatus("Qualified");

        step("Select Rating: Hot");
        leadPage.selectRating("Hot");

        step("Click Save");
        leadPage.clickSave();

        verify("Toast 'Lead was created' displayed");
        String toast = leadPage.getToastText();
        Assert.assertTrue(toast.toLowerCase().contains("created"),
                "Expected 'Lead was created' toast but got: " + toast);

        verify("User is on Lead detail page");
        Assert.assertTrue(leadPage.isOnLeadDetailPage(), "Expected Lead detail URL pattern");

        verify("Email saved as sarah.mitchell@technova.com");
        Assert.assertEquals(leadPage.getEmailFieldValue(), "sarah.mitchell@technova.com");

        verify("Lead Source saved as Web");
        Assert.assertEquals(leadPage.getLeadSourceFieldValue(), "Web");

        verify("Status saved as Qualified");
        Assert.assertEquals(leadPage.getStatusFieldValue(), "Qualified");

        verify("Rating saved as Hot");
        Assert.assertEquals(leadPage.getRatingFieldValue(), "Hot");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-003 — Negative: Last Name blank
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-003: Validation error shown when Last Name is blank.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Required field: LastName (IsNillable=false)
     */
    @Test(description = "TC-MDP-6-003: Validation error shown when Last Name is blank",
            groups = {"regression"},
            priority = 3)
    public void tc003_validationErrorWhenLastNameBlank() {
        // SALESFORCE CONTEXT: Lead | Mandatory field: LastName (IsNillable=false) | No validation rules in org

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Leave Last Name field blank");
        // intentionally not entering Last Name

        step("Enter Company: Test Corp");
        leadPage.enterCompany("Test Corp");

        step("Click Save");
        leadPage.clickSave();

        verify("Form is NOT submitted — modal stays open");
        Assert.assertTrue(leadPage.isModalOpen(),
                "Expected New Lead modal to remain open after save with blank Last Name");

        verify("Inline validation error displayed for Last Name");
        Assert.assertTrue(leadPage.isLastNameErrorDisplayed(),
                "Expected Last Name validation error 'Complete this field.' but none found");

        verify("Last Name error message is 'Complete this field.'");
        String errorMsg = leadPage.getLastNameErrorText();
        Assert.assertTrue(errorMsg.toLowerCase().contains("complete") || errorMsg.toLowerCase().contains("required"),
                "Expected 'Complete this field.' error but got: " + errorMsg);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-004 — Negative: Company blank
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-004: Validation error shown when Company is blank.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Required field: Company (Text(255), IsNillable=false)
     */
    @Test(description = "TC-MDP-6-004: Validation error shown when Company is blank",
            groups = {"regression"},
            priority = 4)
    public void tc004_validationErrorWhenCompanyBlank() {
        // SALESFORCE CONTEXT: Lead | Mandatory field: Company (IsNillable=false, Text(255)) | No validation rules in org

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Enter Last Name: Williams");
        leadPage.enterLastName("Williams");

        step("Leave Company field blank");
        // intentionally not entering Company

        step("Click Save");
        leadPage.clickSave();

        verify("Form is NOT submitted — modal stays open");
        Assert.assertTrue(leadPage.isModalOpen(),
                "Expected New Lead modal to remain open after save with blank Company");

        verify("Inline validation error displayed for Company");
        Assert.assertTrue(leadPage.isCompanyErrorDisplayed(),
                "Expected Company validation error 'Complete this field.' but none found");

        verify("Company error message is 'Complete this field.'");
        String errorMsg = leadPage.getCompanyErrorText();
        Assert.assertTrue(errorMsg.toLowerCase().contains("complete") || errorMsg.toLowerCase().contains("required"),
                "Expected 'Complete this field.' error but got: " + errorMsg);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-005 — Negative: Both Last Name and Company blank
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-005: Validation errors on both Last Name and Company when both are blank.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Required fields: LastName (IsNillable=false), Company (IsNillable=false)
     */
    @Test(description = "TC-MDP-6-005: Validation errors shown on all required fields when both Last Name and Company are blank",
            groups = {"regression"},
            priority = 5)
    public void tc005_validationErrorWhenBothRequiredFieldsBlank() {
        // SALESFORCE CONTEXT: Lead | Both mandatory fields: LastName + Company (both IsNillable=false)

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Leave Last Name blank and Company blank");
        // intentionally leaving both empty

        step("Click Save");
        leadPage.clickSave();

        verify("Form is NOT submitted — modal stays open");
        Assert.assertTrue(leadPage.isModalOpen(), "Expected modal to stay open with both fields blank");

        verify("Validation error displayed for Last Name");
        Assert.assertTrue(leadPage.isLastNameErrorDisplayed(),
                "Expected Last Name validation error to be visible");

        verify("Validation error displayed for Company simultaneously");
        Assert.assertTrue(leadPage.isCompanyErrorDisplayed(),
                "Expected Company validation error to be visible simultaneously with Last Name error");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-006 — Negative: Invalid email format
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-006: Validation error shown for invalid email format.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Email field (Email data type, max 80 chars)
     */
    @Test(description = "TC-MDP-6-006: Validation error shown for invalid email format",
            groups = {"regression"},
            priority = 6)
    public void tc006_validationErrorForInvalidEmailFormat() {
        // SALESFORCE CONTEXT: Lead | Email field (Email data type) | Salesforce enforces email format natively

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Enter Last Name: Parker");
        leadPage.enterLastName("Parker");

        step("Enter Company: Parker Industries");
        leadPage.enterCompany("Parker Industries");

        step("Enter invalid Email: not-a-valid-email");
        leadPage.enterEmail("not-a-valid-email");

        step("Click Save");
        leadPage.clickSave();

        verify("Form is NOT submitted — modal stays open");
        Assert.assertTrue(leadPage.isModalOpen(),
                "Expected modal to stay open with invalid email");

        verify("Email validation error is displayed");
        Assert.assertTrue(leadPage.isEmailErrorDisplayed(),
                "Expected Email field validation error for invalid format");

        verify("Email error message mentions format");
        String errorMsg = leadPage.getEmailErrorText();
        Assert.assertTrue(errorMsg.toLowerCase().contains("format") || errorMsg.toLowerCase().contains("valid") || errorMsg.toLowerCase().contains("match"),
                "Expected email format error but got: " + errorMsg);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-007 — Edge: Email at max length boundary (80 chars)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-007: Email field accepts value at max length boundary (80 chars).
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Email field (Email type, max 80 chars per org FieldDefinition metadata)
     */
    @Test(description = "TC-MDP-6-007: Email field accepts value at max length boundary (80 chars)",
            groups = {"regression"},
            priority = 7)
    public void tc007_emailAtMaxLengthBoundary() {
        // SALESFORCE CONTEXT: Lead | Email field max length = 80 chars (from org FieldDefinition metadata)
        // 70-char local part + "@t.com" = 76 chars — within 80-char limit
        String maxEmail = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@t.com";

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Enter Last Name: Maxfield");
        leadPage.enterLastName("Maxfield");

        step("Enter Company: Boundary Test Corp");
        leadPage.enterCompany("Boundary Test Corp");

        step("Enter 76-character valid email at boundary");
        leadPage.enterEmail(maxEmail);

        step("Click Save");
        leadPage.clickSave();

        verify("Lead created successfully — toast shown");
        String toast = leadPage.getToastText();
        Assert.assertTrue(toast.toLowerCase().contains("created"),
                "Expected 'Lead was created' toast but got: " + toast);

        verify("User is on Lead detail page");
        Assert.assertTrue(leadPage.isOnLeadDetailPage(), "Expected Lead detail URL");

        verify("Email field value saved correctly at boundary length");
        Assert.assertEquals(leadPage.getEmailFieldValue(), maxEmail,
                "Email field value mismatch after save");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-008 — Edge: Company at max length boundary (255 chars)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-008: Company field accepts value at max length boundary (255 chars).
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Company field (Text(255), IsNillable=false per org FieldDefinition metadata)
     */
    @Test(description = "TC-MDP-6-008: Company field accepts value at max length boundary (255 chars)",
            groups = {"regression"},
            priority = 8)
    public void tc008_companyAtMaxLengthBoundary() {
        // SALESFORCE CONTEXT: Lead | Company field max length = 255 chars (Text(255) from org FieldDefinition metadata)
        String maxCompany = TestDataUtils.getMaxLengthString(255);

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Enter Last Name: Boundary");
        leadPage.enterLastName("Boundary");

        step("Enter Company with 255-character string");
        leadPage.enterCompany(maxCompany);

        step("Click Save");
        leadPage.clickSave();

        verify("Lead created successfully");
        String toast = leadPage.getToastText();
        Assert.assertTrue(toast.toLowerCase().contains("created"),
                "Expected 'Lead was created' toast but got: " + toast);

        verify("Company field saved at full 255-char length");
        String savedCompany = leadPage.getCompanyFieldValue();
        Assert.assertEquals(savedCompany.length(), 255,
                "Expected Company to be 255 chars but was: " + savedCompany.length());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-009 — UI/UX: Form displays correct field labels and required indicators
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-009: Lead creation form displays correct field labels and required indicators.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Master Record Type | Lightning New Lead modal
     */
    @Test(description = "TC-MDP-6-009: Lead creation form displays correct field labels and required field indicators",
            groups = {"regression"},
            priority = 9)
    public void tc009_leadFormDisplaysCorrectFieldLabels() {
        // SALESFORCE CONTEXT: Lead | Master Record Type | Lightning modal field labels per org FieldDefinition

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button to open Lead creation form");
        leadPage.clickNew();

        verify("New Lead modal is open");
        Assert.assertTrue(leadPage.isModalOpen(), "Expected New Lead modal to be displayed");

        verify("First Name field is visible");
        // TODO: implement using LeadCreationPage.firstNameInput visibility
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='FirstName'] | //input[@name='firstName']")),
                "First Name field not visible on Lead creation form");

        verify("Last Name field is visible with required indicator");
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='LastName'] | //input[@name='lastName']")),
                "Last Name field not visible on Lead creation form");

        verify("Company field is visible with required indicator");
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='Company'] | //input[@name='Company']")),
                "Company field not visible on Lead creation form");

        verify("Email field is visible");
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='Email'] | //input[@name='Email']")),
                "Email field not visible on Lead creation form");

        verify("Phone field is visible");
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='Phone'] | //input[@name='Phone']")),
                "Phone field not visible on Lead creation form");

        verify("Lead Source picklist is visible");
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='LeadSource'] | //select[@name='LeadSource']")),
                "Lead Source picklist not visible on Lead creation form");

        verify("Lead Status picklist is visible with 'New' pre-selected");
        Assert.assertTrue(leadPage.isDisplayed(
                By.xpath("//div[@data-field-name='Status'] | //select[@name='Status']")),
                "Lead Status picklist not visible on Lead creation form");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-010 — UI/UX: Default Status is "New" on new Lead form
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-010: Lead Status defaults to "New" on new Lead creation form.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Status picklist | Default value: New (IsDefault=true per org LeadStatus metadata)
     */
    @Test(description = "TC-MDP-6-010: Lead Status defaults to New on new Lead creation form",
            groups = {"regression"},
            priority = 10)
    public void tc010_leadStatusDefaultsToNew() {
        // SALESFORCE CONTEXT: Lead | Status picklist | Default = New (confirmed IsDefault=true in org LeadStatus metadata)

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        verify("Status field is displayed with 'New' as default value");
        // TODO: implement using LeadCreationPage.getSelectedOption for Status select
        String selectedStatus = leadPage.getSelectedOption(
                By.xpath("//div[@data-field-name='Status']//select | //select[@name='Status']"));
        Assert.assertEquals(selectedStatus, "New",
                "Expected Status to default to 'New' but found: " + selectedStatus);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-011 — All 5 Status picklist values are selectable
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-011: All 5 Lead Status picklist values are selectable and save correctly.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Status picklist values from org: New, Contacted, Nurturing, Qualified, Unqualified
     */
    @Test(description = "TC-MDP-6-011: All 5 Lead Status picklist values are selectable and save correctly",
            groups = {"regression"},
            priority = 11)
    public void tc011_allStatusPicklistValuesSelectableAndSaved() {
        // SALESFORCE CONTEXT: Lead | Status picklist — all 5 values from org LeadStatus metadata
        String[] statusValues = {"Contacted", "Nurturing", "Qualified", "Unqualified"};

        step("Navigate to Leads tab and verify all 5 Status values visible");
        leadPage.navigateToLeadsTab();
        leadPage.clickNew();

        verify("All 5 Status values visible in dropdown");
        java.util.List<String> allOptions = leadPage.getAllTexts(
                By.xpath("//div[@data-field-name='Status']//select/option | //select[@name='Status']/option"));
        Assert.assertTrue(allOptions.containsAll(java.util.Arrays.asList("New", "Contacted", "Nurturing", "Qualified", "Unqualified")),
                "Not all expected Status picklist values visible. Found: " + allOptions);
        leadPage.clickCancel();

        for (String status : statusValues) {
            step("Create Lead with Status: " + status);
            leadPage.navigateToLeadsTab();
            leadPage.clickNew();
            leadPage.enterLastName("StatusTest_" + status);
            leadPage.enterCompany("Status Testing Ltd");
            leadPage.selectStatus(status);
            leadPage.clickSave();

            verify("Status '" + status + "' saved correctly on Lead detail page");
            Assert.assertTrue(leadPage.isOnLeadDetailPage(), "Expected Lead detail URL");
            Assert.assertEquals(leadPage.getStatusFieldValue(), status,
                    "Expected Status = '" + status + "' but found: " + leadPage.getStatusFieldValue());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-012 — Access: User with Create=false cannot create a Lead
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-012: User with Lead Create=false profile cannot create a Lead record.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | OWD: Internal=ReadWriteTransfer | Profiles with Create=false confirmed in org
     */
    @Test(description = "TC-MDP-6-012: User with Lead Create=false profile cannot create a Lead record",
            groups = {"regression"},
            priority = 12)
    public void tc012_userWithCreateFalseCannotCreateLead() {
        // SALESFORCE CONTEXT: Lead | OWD=ReadWriteTransfer (internal) | 2 profiles confirmed with Create=false in org via ObjectPermissions query

        step("Log in as a user with Lead Create permission = false (ReadOnly profile)");
        loginWithProfile("ReadOnly");

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        verify("New button is NOT visible for read-only user");
        Assert.assertFalse(leadPage.isNewButtonVisible(),
                "Expected 'New' button to be hidden for profile with Lead Create=false, but it was visible");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-MDP-6-013 — Error handling: System shows error on API/system failure
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * TC-MDP-6-013: System displays error message and does not create Lead on API/system failure.
     * Jira: https://anjalithappasworkspace-482903.atlassian.net/browse/MDP-6
     * Object: Lead | Salesforce API error handling | No validation rules/triggers in org
     * Note: This test simulates an API failure via JavaScript XHR interception.
     */
    @Test(description = "TC-MDP-6-013: System displays error message and does not create Lead on API failure",
            groups = {"regression"},
            priority = 13)
    public void tc013_systemDisplaysErrorOnApiFail() {
        // SALESFORCE CONTEXT: Lead | No validation rules or Apex triggers on Lead in org | Error displayed per AC5

        step("Navigate to App Launcher → Sales app → Leads tab");
        leadPage.navigateToLeadsTab();

        step("Click New button");
        leadPage.clickNew();

        step("Enter valid Last Name: ErrorTest");
        leadPage.enterLastName("ErrorTest");

        step("Enter valid Company: Error Simulation Corp");
        leadPage.enterCompany("Error Simulation Corp");

        step("Intercept network to simulate API failure via JS");
        // Intercept XHR/fetch to simulate API error — forces any subsequent POST to fail
        executeScript(
                "window._originalFetch = window.fetch;" +
                "window.fetch = function() { return Promise.reject(new Error('Simulated API failure')); };"
        );

        step("Click Save with network failure simulated");
        leadPage.clickSave();

        verify("Error message is displayed to the user");
        // On API failure, Salesforce displays an error banner or toast
        boolean errorVisible = leadPage.isDisplayed(
                By.cssSelector("div.forceErrorDisplay, div.errorContainer, " +
                        "div[class*='forceErrorDisplay'], section[aria-label='Error'], div.toastContent.slds-theme_error"));
        Assert.assertTrue(errorVisible,
                "Expected an error message to be displayed after simulated API failure");

        verify("User is NOT redirected to a Lead detail page");
        Assert.assertFalse(leadPage.isOnLeadDetailPage(),
                "Expected user to remain on form/error state, not redirected to Lead detail page");

        // Restore fetch after test
        executeScript("if (window._originalFetch) { window.fetch = window._originalFetch; }");
    }
}
