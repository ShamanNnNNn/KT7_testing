package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.List;

public class ProductSearchTest extends BaseGridTest {

    @Test(groups = {"smoke"})
    public void testAddProductToCart() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        List<WebElement> addButtons = driver.findElements(By.cssSelector(".btn_inventory"));
        Assert.assertTrue(addButtons.size() > 0, "No products found");

        String productName = driver.findElement(By.className("inventory_item_name")).getText();
        addButtons.get(0).click();

        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        Assert.assertEquals(cartBadge.getText(), "1", "Cart count incorrect");

        driver.findElement(By.className("shopping_cart_link")).click();
        String cartProductName = driver.findElement(By.className("inventory_item_name")).getText();
        Assert.assertEquals(cartProductName, productName, "Wrong product in cart");
    }

    @Test(groups = {"regression"})
    public void testProductSorting() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        WebElement sortDropdown = driver.findElement(By.className("product_sort_container"));
        sortDropdown.click();
        sortDropdown.findElement(By.xpath("//option[@value='lohi']")).click();

        List<WebElement> prices = driver.findElements(By.className("inventory_item_price"));
        double prevPrice = 0.0;
        for (WebElement priceElem : prices) {
            String priceText = priceElem.getText().replace("$", "");
            double currentPrice = Double.parseDouble(priceText);
            Assert.assertTrue(currentPrice >= prevPrice, "Prices not sorted correctly");
            prevPrice = currentPrice;
        }
    }
}