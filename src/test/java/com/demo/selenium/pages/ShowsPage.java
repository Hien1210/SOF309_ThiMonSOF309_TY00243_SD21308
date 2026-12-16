package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ShowsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public ShowsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("show-table")));
    }

    public String welcomeText() {
        return driver.findElement(By.id("welcome-user")).getText();
    }

    public void create(String code, String title, String price, String seats, String genre) {
        driver.findElement(By.id("code")).sendKeys(code);
        driver.findElement(By.id("title")).sendKeys(title);
        driver.findElement(By.id("ticketPrice")).sendKeys(price);
        driver.findElement(By.id("seats")).sendKeys(seats);
        driver.findElement(By.id("genre")).sendKeys(genre);
        driver.findElement(By.id("btn-save")).click();
    }

    public String successText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg"))).getText();
    }

    public List<WebElement> rows() {
        return driver.findElements(By.cssSelector("#show-table tbody tr"));
    }

    public List<WebElement> rowsWithCode(String code) {
        return driver.findElements(By.cssSelector("#show-table tbody tr[data-show-code='" + code + "']"));
    }

    public WebElement rowWithCode(String code) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#show-table tbody tr[data-show-code='" + code + "']")));
    }

    public String idForCode(String code) {
        return rowWithCode(code).findElements(By.tagName("td")).get(0).getText();
    }

    public void edit(String id) {
        driver.findElement(By.id("btn-edit-" + id)).click();
    }

    public String formId() {
        return driver.findElement(By.id("show-id")).getAttribute("value");
    }

    public String formCode() {
        return driver.findElement(By.id("code")).getAttribute("value");
    }

    public String formTitle() {
        return driver.findElement(By.id("title")).getAttribute("value");
    }

    public String formPrice() {
        return driver.findElement(By.id("ticketPrice")).getAttribute("value");
    }

    public String formSeats() {
        return driver.findElement(By.id("seats")).getAttribute("value");
    }

    public String formGenre() {
        return driver.findElement(By.id("genre")).getAttribute("value");
    }

    public void changeTitleAndPrice(String title, String price) {
        WebElement titleInput = driver.findElement(By.id("title"));
        titleInput.clear();
        titleInput.sendKeys(title);
        WebElement priceInput = driver.findElement(By.id("ticketPrice"));
        priceInput.clear();
        priceInput.sendKeys(price);
        driver.findElement(By.id("btn-save")).click();
    }

    public void delete(String id) {
        driver.findElement(By.id("btn-delete-" + id)).click();
    }

    public void search(String keyword) {
        WebElement input = driver.findElement(By.id("search-input"));
        input.clear();
        input.sendKeys(keyword);
        driver.findElement(By.id("btn-search")).click();
    }
}
