package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.BasePage;
import com.poly.sof309.ui.utils.DriverManager;
import com.poly.sof309.ui.utils.TestWebServer;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.time.Duration;

/**
 * [Y4] Lớp cơ sở dùng chung cho toàn bộ kịch bản Selenium UI TestNG.
 * Khởi tạo TestWebServer (hoặc dùng -DbaseUrl) theo Suite và WebDriver theo từng Test Method.
 */
public abstract class BaseUiTest {
    protected static String baseUrl;
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        baseUrl = TestWebServer.startIfNeeded();
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        TestWebServer.stop();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {
        if (baseUrl == null) {
            baseUrl = TestWebServer.startIfNeeded();
        }
        driver = DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        long slowMo = BasePage.getSlowMoMs();
        if (driver != null && slowMo > 0) {
            new Actions(driver).pause(Duration.ofMillis(slowMo * 2)).perform();
        }
        DriverManager.quitDriver();
    }
}
