package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CinemaSeleniumTest {
    private static final AtomicInteger CODE_SEQUENCE =
            new AtomicInteger((int) (System.currentTimeMillis() % 900_000) + 100_000);
    private final String baseUrl = System.getProperty("baseUrl", "http://localhost:8081");
    private WebDriver driver;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1400,900");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void saveScreenshotAndClose(TestInfo info) {
        if (driver == null) {
            return;
        }
        try {
            Path directory = Path.of("target", "selenium-screenshots");
            Files.createDirectories(directory);
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), directory.resolve(info.getTestMethod().orElseThrow().getName() + ".png"),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException error) {
            System.err.println("Could not save Selenium screenshot: " + error.getMessage());
        } finally {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC_SE_01 - successful registration shows login form")
    void tcSe01RegisterSuccess() {
        String username = uniqueUsername();
        RegisterPage page = new RegisterPage(driver, baseUrl).open();
        page.register(username, username + "@cinema.local", "Abc123", "Abc123");
        assertTrue(page.successText().contains("Đăng ký thành công"));
        assertTrue(page.isLoginFormVisible());
    }

    @Test
    @DisplayName("TC_SE_02 - duplicate username preserves registration input")
    void tcSe02DuplicateUsername() {
        String email = uniqueUsername() + "@cinema.local";
        RegisterPage page = new RegisterPage(driver, baseUrl).open();
        page.register("ADMIN", email, "Abc123", "Abc123");
        assertFalse(page.errorText().isBlank());
        assertTrue(page.isRegisterFormVisible());
        assertEquals("ADMIN", page.usernameValue());
        assertEquals(email, page.emailValue());
    }

    @Test
    @DisplayName("TC_SE_03 - successful login opens shows")
    void tcSe03LoginSuccess() {
        new LoginPage(driver, baseUrl).open().login("admin", "Admin123");
        waitForShows();
        assertTrue(new ShowsPage(driver).welcomeText().contains("admin"));
    }

    @Test
    @DisplayName("TC_SE_04 - wrong password keeps login form and shows error")
    void tcSe04WrongPassword() {
        LoginPage page = new LoginPage(driver, baseUrl).open();
        page.login("admin", "Sai123");
        assertFalse(page.errorText().isBlank());
        assertTrue(page.isFormVisible());
        assertFalse(driver.getCurrentUrl().endsWith("/shows"));
    }

    @Test
    @DisplayName("TC_SE_05 - create show displays new row")
    void tcSe05CreateShow() {
        ShowsPage page = loginAndOpenShows();
        String code = uniqueCode();
        page.create(code, "Phim kiểm thử", "100000", "10", "Drama");
        assertTrue(page.successText().contains("Thêm suất chiếu"));
        assertEquals(1, page.rowsWithCode(code).size());
        var cells = page.rowWithCode(code).findElements(By.tagName("td"));
        assertEquals(code, cells.get(1).getText());
        assertEquals("Phim kiểm thử", cells.get(2).getText());
        assertEquals(100000, Double.parseDouble(cells.get(3).getText()));
        assertEquals("10", cells.get(4).getText());
        assertEquals("Drama", cells.get(5).getText());
    }

    @Test
    @DisplayName("TC_SE_06 - edit updates the same show ID")
    void tcSe06EditShow() {
        ShowsPage page = loginAndOpenShows();
        String code = uniqueCode();
        page.create(code, "Phim ban đầu", "100000", "10", "Drama");
        String id = page.idForCode(code);
        int previousCount = page.rows().size();

        page.edit(id);
        assertEquals(id, page.formId());
        assertEquals(code, page.formCode());
        assertEquals("Phim ban đầu", page.formTitle());
        assertEquals(100000, Double.parseDouble(page.formPrice()));
        assertEquals("10", page.formSeats());
        assertEquals("Drama", page.formGenre());
        page.changeTitleAndPrice("Phim đã sửa", "120000");

        assertTrue(page.successText().contains("Cập nhật suất chiếu"));
        assertEquals(previousCount, page.rows().size());
        assertEquals(id, page.idForCode(code));
        var cells = page.rowWithCode(code).findElements(By.tagName("td"));
        assertEquals("Phim đã sửa", cells.get(2).getText());
        assertEquals(120000, Double.parseDouble(cells.get(3).getText()));
        assertEquals("10", cells.get(4).getText());
        assertEquals("Drama", cells.get(5).getText());
    }

    @Test
    @DisplayName("TC_SE_07 - delete removes the show row")
    void tcSe07DeleteShow() {
        ShowsPage page = loginAndOpenShows();
        String code = uniqueCode();
        page.create(code, "Phim cần xóa", "100000", "10", "Drama");
        String id = page.idForCode(code);

        page.delete(id);

        assertTrue(page.successText().contains("Đã xóa suất chiếu"));
        assertTrue(page.rowsWithCode(code).isEmpty());
    }

    @Test
    @DisplayName("TC_SE_08 - search filters shows by title")
    void tcSe08SearchByTitle() {
        ShowsPage page = loginAndOpenShows();
        page.search("Dune");
        assertEquals(1, page.rows().size());
        assertEquals("MV-002", page.rows().get(0).getAttribute("data-show-code"));
    }

    private ShowsPage loginAndOpenShows() {
        new LoginPage(driver, baseUrl).open().login("admin", "Admin123");
        waitForShows();
        return new ShowsPage(driver);
    }

    private void waitForShows() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/shows"));
    }

    private static String uniqueUsername() {
        return "u" + Long.toUnsignedString(System.nanoTime(), 36);
    }

    private static String uniqueCode() {
        return String.format("MV-%06d", CODE_SEQUENCE.getAndIncrement() % 1_000_000);
    }
}
