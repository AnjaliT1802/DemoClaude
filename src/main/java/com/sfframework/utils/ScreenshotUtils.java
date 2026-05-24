package com.sfframework.utils;

import com.sfframework.config.ConfigManager;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {}

    public static String captureScreenshot(String testName) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);
        String fileName = testName.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + timestamp + ".png";
        String dirPath = ConfigManager.getScreenshotDir();
        File destFile = new File(dirPath + File.separator + fileName);

        try {
            File srcFile = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(srcFile, destFile);
            log.info("Screenshot saved: {}", destFile.getAbsolutePath());
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            log.error("Failed to save screenshot for test: {}", testName, e);
            return "";
        }
    }

    public static String captureBase64Screenshot() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture base64 screenshot", e);
            return "";
        }
    }

    public static byte[] captureByteScreenshot() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture byte screenshot", e);
            return new byte[0];
        }
    }

    public static void createScreenshotDirectory() {
        File dir = new File(ConfigManager.getScreenshotDir());
        if (!dir.exists() && dir.mkdirs()) {
            log.info("Screenshot directory created: {}", dir.getAbsolutePath());
        }
    }
}
