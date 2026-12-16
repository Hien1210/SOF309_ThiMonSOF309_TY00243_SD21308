package com.demo.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Quản lý các đối tượng {@link ExtentReports} dùng chung cho TestNG / JUnit / Selenium.
 * Mỗi bộ test ghi ra một file riêng trong {@code target/extent-report/}.
 */
public final class ExtentManager {
    public static final Path REPORT_DIR = Path.of("target", "extent-report");
    public static final Path SELENIUM_SCREENSHOT_DIR = Path.of("target", "selenium-screenshots");

    private static final Map<String, ExtentReports> REPORTS = new LinkedHashMap<>();

    private ExtentManager() {
    }

    /** Lấy (hoặc tạo mới) báo cáo theo tên bộ test, ví dụ "TestNG", "JUnit", "Selenium". */
    public static synchronized ExtentReports get(String suiteName) {
        return REPORTS.computeIfAbsent(suiteName, name -> {
            try {
                Files.createDirectories(REPORT_DIR);
            } catch (IOException e) {
                throw new IllegalStateException("Không tạo được thư mục báo cáo " + REPORT_DIR, e);
            }
            Path file = REPORT_DIR.resolve(name + "-ExtentReport.html");
            ExtentSparkReporter spark = new ExtentSparkReporter(file.toString());
            spark.config().setDocumentTitle("Cinema Ticket Mini - " + name + " Report");
            spark.config().setReportName("SOF309 - " + name + " Test Report");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setEncoding("UTF-8");

            ExtentReports extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Cinema Ticket Mini");
            extent.setSystemInfo("Suite", name);
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            return extent;
        });
    }

    public static synchronized void flush(String suiteName) {
        ExtentReports extent = REPORTS.get(suiteName);
        if (extent != null) {
            extent.flush();
        }
    }

    public static synchronized void flushAll() {
        REPORTS.values().forEach(ExtentReports::flush);
    }

    /** Đọc ảnh chụp màn hình Selenium (nếu có) và trả về Base64 để nhúng thẳng vào báo cáo HTML. */
    public static String seleniumScreenshotBase64(String methodName) {
        Path png = SELENIUM_SCREENSHOT_DIR.resolve(methodName + ".png");
        if (!Files.exists(png)) {
            return null;
        }
        try {
            return Base64.getEncoder().encodeToString(Files.readAllBytes(png));
        } catch (IOException e) {
            return null;
        }
    }
}
