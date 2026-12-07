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
 * [Y4 & Y6] Lớp nền tảng Page Object Model (BasePage).
 * Quản lý WebDriverWait tường minh (Explicit Wait) cho mọi thao tác DOM,
 * tập trung hóa SweetAlert2 Locators dùng chung và hỗ trợ Demo SlowMo (-DslowMoMs).
 */
public abstract class BasePage {
    protected static final By SWAL_TITLE = By.cssSelector(".swal2-title");
    protected static final By SWAL_MESSAGE = By.cssSelector(".swal2-html-container");
    protected static final By SWAL_CONFIRM = By.cssSelector(".swal2-confirm");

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

    protected boolean isSwalMessageDisplayed() {
        return isDisplayed(SWAL_MESSAGE);
    }

    protected String getSwalTitle() {
        return getText(SWAL_TITLE);
    }

    protected String getSwalMessage() {
        return getText(SWAL_MESSAGE);
    }

    protected void clickSwalConfirm() {
        click(SWAL_CONFIRM);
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
