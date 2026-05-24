package com.sfframework.utils;

import com.github.javafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TestDataUtils {

    private static final Faker faker = new Faker();
    private static final Random random = new Random();
    private static final DateTimeFormatter SF_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private TestDataUtils() {}

    // Standard fields
    public static String getFirstName()         { return faker.name().firstName(); }
    public static String getLastName()          { return faker.name().lastName(); }
    public static String getFullName()          { return faker.name().fullName(); }
    public static String getEmail()             { return faker.internet().emailAddress(); }
    public static String getUniqueEmail()       { return "test_" + System.currentTimeMillis() + "@testorg.com"; }
    public static String getPhoneNumber()       { return faker.phoneNumber().phoneNumber(); }
    public static String getAddress()           { return faker.address().streetAddress(); }
    public static String getCity()              { return faker.address().city(); }
    public static String getZipCode()           { return faker.address().zipCode(); }
    public static String getCompanyName()       { return faker.company().name(); }
    public static String getUsername()          { return faker.name().username(); }

    // Numeric
    public static int    getRandomNumber(int min, int max) { return faker.number().numberBetween(min, max); }
    public static double getRandomDouble(int min, int max) { return faker.number().randomDouble(2, min, max); }
    public static String getRandomDigits(int length)       { return faker.number().digits(length); }

    // String
    public static String getRandomString(int length)       { return faker.lorem().characters(length, true, false); }
    public static String getRandomAlphanumeric(int length) { return faker.lorem().characters(length, true, true); }
    public static String getLongText()                     { return faker.lorem().paragraph(5); }

    // Date
    public static String getCurrentDate()          { return LocalDate.now().format(SF_DATE_FORMAT); }
    public static String getCurrentDateTime()      { return java.time.LocalDateTime.now().toString(); }
    public static String getFutureDate(int days)   { return LocalDate.now().plusDays(days).format(SF_DATE_FORMAT); }
    public static String getPastDate(int days)     { return LocalDate.now().minusDays(days).format(SF_DATE_FORMAT); }

    // Boundary / Security
    public static String getEmptyString()          { return ""; }
    public static String getWhitespace()           { return "   "; }
    public static String getSpecialChars()         { return "!@#$%^&*()_+{}|:<>?"; }
    public static String getSqlInjection()         { return "' OR '1'='1'; DROP TABLE Lead; --"; }
    public static String getXssPayload()           { return "<script>alert('XSS')</script>"; }
    public static String getMaxLengthString(int n) { return "A".repeat(n); }
    public static String getExceedMaxLengthString(int n) { return "A".repeat(n + 1); }

    // ID
    public static String getUniqueId()    { return UUID.randomUUID().toString(); }
    public static String getTimestampId() { return String.valueOf(System.currentTimeMillis()); }

    // Salesforce-specific
    public static String getSalesforceId() {
        // 15-character Salesforce-format ID (alphanumeric, starts with object key prefix)
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder("00Q"); // Lead prefix
        for (int i = 0; i < 12; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }

    public static String getOpportunityAmount(double min, double max) {
        double amount = min + (max - min) * random.nextDouble();
        return String.format("%.2f", amount);
    }

    /** Returns a future date formatted as YYYY-MM-DD (Salesforce date field format). */
    public static String getCloseDate() {
        return getFutureDate(30);
    }

    /** Picks a random valid stage from the provided picklist metadata values. */
    public static String getStageName(List<String> validStages) {
        return validStages.get(random.nextInt(validStages.size()));
    }

    public static String getCurrencyCode() {
        String[] codes = {"USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF"};
        return codes[random.nextInt(codes.length)];
    }
}
