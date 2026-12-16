package com.demo.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Listener TestNG ghi kết quả ra Extent Report ({@code target/extent-report/TestNG-ExtentReport.html}).
 * Được đăng ký tự động qua {@code META-INF/services/org.testng.ITestNGListener},
 * nên hoạt động cả khi chạy theo {@code testng.xml} lẫn khi chạy {@code -Dgroups=smoke}.
 */
public class ExtentTestNGListener implements ITestListener, ISuiteListener {
    private static final String SUITE = "TestNG";
    private final Map<ITestResult, ExtentTest> tests = new ConcurrentHashMap<>();

    private ExtentReports extent() {
        return ExtentManager.get(SUITE);
    }

    private ExtentTest start(ITestResult result) {
        String description = result.getMethod().getDescription();
        String name = (description == null || description.isBlank()) ? result.getName() : description;
        ExtentTest test = extent().createTest(name, result.getMethod().getQualifiedName());
        String[] groups = result.getMethod().getGroups();
        if (groups.length > 0) {
            test.assignCategory(groups);
        }
        tests.put(result, test);
        return test;
    }

    @Override
    public void onTestStart(ITestResult result) {
        start(result);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        tests.get(result).pass("PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = tests.get(result);
        if (test == null) {
            test = start(result);
        }
        test.fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = tests.get(result);
        if (test == null) {
            test = start(result);
        }
        if (result.getThrowable() != null) {
            test.skip(result.getThrowable());
        } else {
            test.skip("SKIPPED");
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.flush(SUITE);
    }

    @Override
    public void onFinish(org.testng.ITestContext context) {
        ExtentManager.flush(SUITE);
    }
}
