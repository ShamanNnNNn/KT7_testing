package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseGridTest {

    @Test(groups = {"smoke", "regression"})
    public void testSuccessfulLogin() {
        driver.get("https://www.saucedemo.com/");

        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("inventory.html"),
                "Login failed, still on login page");

        WebElement inventoryContainer = driver.findElement(By.className("inventory_list"));
        Assert.assertTrue(inventoryContainer.isDisplayed(), "Products not displayed");
    }

    @Test(groups = {"regression"})
    public void testLoginWithInvalidCredentials() {
        driver.get("https://www.saucedemo.com/");

        driver.findElement(By.id("password")).sendKeys("wrongpassword");
        driver.findElement(By.id("login-button")).click();

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        Assert.assertTrue(errorMsg.isDisplayed(), "Error message not shown");
        Assert.assertTrue(errorMsg.getText().contains("Username and password do not match"));
    }

    @Test(groups = {"regression"})
    public void testLockedOutUser() {
        driver.get("https://www.saucedemo.com/");

        driver.findElement(By.id("user-name")).sendKeys("locked_out_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        Assert.assertTrue(errorMsg.getText().contains("locked out"));
    }
}