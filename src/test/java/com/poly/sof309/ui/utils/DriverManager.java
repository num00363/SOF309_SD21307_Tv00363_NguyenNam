package com.poly.sof309.ui.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * [Y4 & Y5] Quản lý vòng đời Chrome WebDriver an toàn đa luồng bằng ThreadLocal.
 * Hỗ trợ tự động chuyển sang chế độ Chrome Headless khi chạy trên GitHub Actions (CI=true)
 * hoặc khi truyền -Dheadless=true.
 */
public final class DriverManager {
    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver initDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");

        boolean isCi = System.getenv("CI") != null && !System.getenv("CI").isBlank();
        boolean isHeadlessProp = Boolean.parseBoolean(System.getProperty("headless", "false"));

        if (isCi || isHeadlessProp) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--window-size=1920,1080");
        }

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
        if (!isCi && !isHeadlessProp) {
            driver.manage().window().maximize();
        }
        DRIVER_HOLDER.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER_HOLDER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER_HOLDER.remove();
            }
        }
    }
}
