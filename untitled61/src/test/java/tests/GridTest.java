package tests;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.net.URL;

public class GridTest {

    @Test
    public void testChromeOnGrid() throws Exception {
        System.out.println("=== Запуск теста на Chrome через Selenium Grid ===");

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName("chrome");

        WebDriver driver = new RemoteWebDriver(
                new URL("http://localhost:4444"),
                capabilities
        );

        driver.get("https://www.google.com");
        String title = driver.getTitle();
        System.out.println("Заголовок страницы: " + title);

        Assert.assertTrue(title.contains("Google"), "Заголовок должен содержать Google");

        driver.quit();
        System.out.println("=== Тест на Chrome успешно завершен ===");
    }

    @Test
    public void testFirefoxOnGrid() throws Exception {
        System.out.println("=== Запуск теста на Firefox через Selenium Grid ===");

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName("firefox");

        WebDriver driver = new RemoteWebDriver(
                new URL("http://localhost:4444"),
                capabilities
        );

        driver.get("https://www.google.com");
        String title = driver.getTitle();
        System.out.println("Заголовок страницы: " + title);

        Assert.assertTrue(title.contains("Google"), "Заголовок должен содержать Google");

        driver.quit();
        System.out.println("=== Тест на Firefox успешно завершен ===");
    }

    @Test
    public void testYandexOnChrome() throws Exception {
        System.out.println("=== Запуск теста Яндекс на Chrome ===");

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName("chrome");

        WebDriver driver = new RemoteWebDriver(
                new URL("http://localhost:4444"),
                capabilities
        );

        driver.get("https://ya.ru");
        String title = driver.getTitle();
        System.out.println("Заголовок страницы: " + title);

        Assert.assertTrue(title.contains("Яндекс") || title.contains("Yandex"),
                "Заголовок должен содержать Яндекс");

        driver.quit();
        System.out.println("=== Тест Яндекс на Chrome успешно завершен ===");
    }
}