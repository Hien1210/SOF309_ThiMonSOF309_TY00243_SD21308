package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {
    private final WebDriver driver;
    private final String baseUrl;
    private final WebDriverWait wait;

    public RegisterPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public RegisterPage open() {
        driver.get(baseUrl + "/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("register-form")));
        return this;
    }

    public void register(String username, String email, String password, String confirmation) {
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("confirmPassword")).sendKeys(confirmation);
        driver.findElement(By.id("btn-register")).click();
    }

    public String errorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("error-msg"))).getText();
    }

    public String successText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg"))).getText();
    }

    public boolean isRegisterFormVisible() {
        return !driver.findElements(By.id("register-form")).isEmpty();
    }

    public boolean isLoginFormVisible() {
        return !driver.findElements(By.id("login-form")).isEmpty();
    }

    public String usernameValue() {
        return driver.findElement(By.id("username")).getAttribute("value");
    }

    public String emailValue() {
        return driver.findElement(By.id("email")).getAttribute("value");
    }
}
