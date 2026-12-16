package com.demo.report;

import com.aventstack.extentreports.ExtentTest;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

/**
 * Extension JUnit 5 ghi kết quả ra Extent Report. Được tự động nạp qua
 * {@code junit.jupiter.extensions.autodetection.enabled=true} (xem {@code junit-platform.properties}).
 *
 * <ul>
 *   <li>Test trong package {@code ...selenium...} -> {@code Selenium-ExtentReport.html}, kèm ảnh chụp màn hình
 *       lấy từ {@code target/selenium-screenshots/<tenMethod>.png} (cả khi Pass lẫn Fail).</li>
 *   <li>Test trong package {@code ...junit...} -> {@code JUnit-ExtentReport.html}.</li>
 * </ul>
 * {@link TestWatcher} chạy sau {@code @AfterEach}, nên ảnh chụp đã tồn tại khi extension này đọc.
 */
public class ExtentJUnitExtension implements TestWatcher {
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ExtentJUnitExtension.class);

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentTest test = createTest(context);
        test.pass("PASSED");
        attachScreenshot(context, test);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        ExtentTest test = createTest(context);
        test.fail(cause);
        attachScreenshot(context, test);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        createTest(context).skip(cause == null ? new RuntimeException("ABORTED") : cause);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        createTest(context).skip("DISABLED: " + reason.orElse(""));
    }

    private static boolean isSelenium(ExtensionContext context) {
        return context.getRequiredTestClass().getName().contains(".selenium.");
    }

    private static String suiteName(ExtensionContext context) {
        return isSelenium(context) ? "Selenium" : "JUnit";
    }

    private ExtentTest createTest(ExtensionContext context) {
        String suite = suiteName(context);
        registerFlushHook(context, suite);
        String className = context.getRequiredTestClass().getSimpleName();
        ExtentTest test = ExtentManager.get(suite).createTest(context.getDisplayName(), context.getUniqueId());
        test.assignCategory(className);
        return test;
    }

    /** Đăng ký 1 lần ở root context: khi toàn bộ test kết thúc thì flush báo cáo ra file HTML. */
    private void registerFlushHook(ExtensionContext context, String suite) {
        ExtensionContext.Store store = context.getRoot().getStore(NAMESPACE);
        store.getOrComputeIfAbsent("flush-" + suite, key -> (ExtensionContext.Store.CloseableResource) () -> ExtentManager.flush(suite));
    }

    private void attachScreenshot(ExtensionContext context, ExtentTest test) {
        if (!isSelenium(context)) {
            return;
        }
        String methodName = context.getRequiredTestMethod().getName();
        String base64 = ExtentManager.seleniumScreenshotBase64(methodName);
        if (base64 != null) {
            test.addScreenCaptureFromBase64String(base64, "Screenshot - " + methodName);
        } else {
            test.warning("Không tìm thấy ảnh chụp màn hình cho " + methodName);
        }
    }
}
