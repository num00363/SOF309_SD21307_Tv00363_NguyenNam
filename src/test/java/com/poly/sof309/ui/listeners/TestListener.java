package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.utils.DriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * =========================================================================
 * [Y4 - Tuần 4] TESTNG LISTENER TỰ ĐỘNG CHỤP ẢNH MÀN HÌNH KHI TEST FAIL
 * Lưu ảnh bằng chứng vào thư mục screenshots/ phục vụ Debug AI (Y5/Y6).
 * =========================================================================
 */
public class TestListener implements ITestListener {
    private static final String SCREENSHOT_DIR = "screenshots";
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public void onStart(ITestContext context) {
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
        } catch (IOException e) {
            System.err.println("[TestListener] Không thể tạo thư mục screenshots: " + e.getMessage());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            String savedPath = captureScreenshot(driver, result.getMethod().getMethodName());
            if (savedPath != null) {
                System.err.println("[SCREENSHOT ON FAILURE] Đã lưu ảnh lỗi tại: " + savedPath);
            }
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.printf("[TESTNG SUMMARY] Suite=%s | Pass=%d | Fail=%d | Skip=%d%n",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    public static String captureScreenshot(WebDriver driver, String prefix) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            Path dir = Paths.get(SCREENSHOT_DIR);
            Files.createDirectories(dir);
            String fileName = prefix + "_" + LocalDateTime.now().format(TS_FMT) + ".png";
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = dir.resolve(fileName).toFile();
            FileUtils.copyFile(src, dest);
            return dest.getPath();
        } catch (IOException e) {
            System.err.println("[TestListener] Lỗi chụp ảnh màn hình: " + e.getMessage());
            return null;
        }
    }
}
