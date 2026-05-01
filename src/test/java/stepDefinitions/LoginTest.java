package stepDefinitions;

import io.cucumber.java.After;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;

public class LoginTest {

    WebDriver driver;
    String inventoryPageUrl = "https://www.saucedemo.com/inventory.html";

    @Given("when the user navigates to login page")
    public void when_the_user_navigates_to_login_page(){
        driver = new ChromeDriver(buildChromeOptions());
        driver.get("https://www.saucedemo.com/");
    }

    @When("the user enters valid username {string} and valid password {string}")
    public void the_user_enters_valid_username_and_valid_password(String userName, String password){
        driver.findElement(By.id("user-name")).sendKeys(userName);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();
    }

    @When("the user enters invalid username {string} and invalid password {string}")
    public void the_user_enters_invalid_username_and_invalid_password(String userName, String password){
        driver.findElement(By.id("user-name")).sendKeys(userName);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();
    }

    @Then("user should be able to view the inventory page")
    public void user_should_be_able_to_view_the_inventory_page(){
        String actualUrl = driver.getCurrentUrl();
        Assert.assertEquals(actualUrl,inventoryPageUrl);
    }

    @Then("user should see the error message {string}")
    public void user_should_see_the_error_message(String expectedMessage){
        String actualMessage = driver.findElement(By.cssSelector("[data-test='error']")).getText();
        Assert.assertEquals(actualMessage, expectedMessage);
    }

    @After
    public void tearDown(){
        if(driver != null){
            driver.quit();
        }
    }

    private ChromeOptions buildChromeOptions() {
        String headlessValue = System.getProperty(
                "headless",
                System.getenv().getOrDefault("HEADLESS", "false")
        );
        boolean headless = Boolean.parseBoolean(headlessValue);

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        return options;
    }
}
