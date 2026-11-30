package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * [Y4 - Tuần 3] Lớp nền tảng Page Object Model (BasePage).
 * Quản lý WebDriverWait tường minh (Explicit Wait) cho mọi thao tác DOM,
 * tuyệt đối không dùng Thread.sleep().
 * Hỗ trợ -DslowMoMs=700 để chạy Demo chậm quan sát trên Chrome local.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public static long getSlowMoMs() {
        if (System.getenv("CI") != null && !System.getenv("CI").isBlank()) {
            return 0L;
        }
        try {
            long val = Long.parseLong(System.getProperty("slowMoMs", "0").trim());
            return Math.max(0L, val);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    protected void pauseForDemo() {
        long ms = getSlowMoMs();
        if (ms > 0) {
            new Actions(driver).pause(Duration.ofMillis(ms)).perform();
        }
    }

    protected void scrollIntoView(WebElement element) {
        if (driver instanceof JavascriptExecutor js) {
            js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
        }
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void type(By locator, String value) {
        WebElement element = waitClickable(locator);
        scrollIntoView(element);
        element.clear();
        element.sendKeys(value);
        pauseForDemo();
    }

    protected void click(By locator) {
        WebElement element = waitClickable(locator);
        scrollIntoView(element);
        element.click();
        pauseForDemo();
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitUrlContains(String fragment) {
        boolean matched = wait.until(ExpectedConditions.urlContains(fragment));
        pauseForDemo();
        return matched;
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
