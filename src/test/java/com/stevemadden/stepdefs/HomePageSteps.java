package com.stevemadden.stepdefs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class HomePageSteps {

    private static final String URL = "https://stevemadden.in/";

    private static final By SEARCH_BOX = By.xpath("//input[@placeholder='Search...']");
    private static final By SEARCH_SUBMIT_ICON = By.xpath("//div[@class='Hwz9X ClJb8']//span[@class='dU7iO nk3_Y']//*[name()='svg']");
    private static final By RESULTS_ICON = By.xpath(
        "//div[contains(@class,'fdk-theme-outlet')]//div[2]//div[2]//div[1]//div[1]//div[1]//ul[1]//li[1]//div[1]//div[1]//*[name()='svg']");
    private static final By SORT_DROPDOWN = By.xpath("//div[@class='sort__selectedSortWrapper___lyRDq']//*[name()='svg']");

    private WebDriver driver;
    private WebDriverWait wait;

    private final Set<String> links = new LinkedHashSet<>();
    private String enteredValue = "";
    private boolean checkboxSelected;
    private boolean otpClicked;
    private String otpScreenText = "";
    private String itemCountText = "";
    private int totalItems = -1;

    @Before
    public void setUp() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        switch (browser) {
            case "firefox":
                FirefoxOptions ff = new FirefoxOptions();
                if (headless) ff.addArguments("-headless", "-width=1920", "-height=1080");
                driver = new FirefoxDriver(ff);
                break;
            case "chrome":
                ChromeOptions ch = new ChromeOptions();
                ch.addArguments("--remote-allow-origins=*", "--window-size=1920,1080");
                if (headless) ch.addArguments("--headless=new");
                driver = new ChromeDriver(ch);
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        if (!headless) driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        System.out.println("Running on browser    : " + browser + (headless ? " (headless)" : ""));
    }

    @After
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    private void safeClick(By by) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);

        try {
            wait.until(ExpectedConditions.elementToBeClickable(by)).click();
            return;
        } catch (Exception ignored) { }

        try {
            new Actions(driver).moveToElement(el).click().perform();
            return;
        } catch (Exception ignored) { }

        js.executeScript(
            "arguments[0].dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window}));", el);
    }

    // ---------- Common ----------

    @Given("I open the Steve Madden home page")
    public void openHome() {
        driver.get(URL);
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a[href]")));
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    // ---------- Scenario 1: all links ----------

    @When("I search for {string} in the header")
    public void searchInHeader(String text) {
        WebElement box = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BOX));
        box.click();
        box.clear();
        box.sendKeys(text);
    }

    @When("I click the search submit icon")
    public void clickSearchSubmit() {
        safeClick(SEARCH_SUBMIT_ICON);
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    @When("I click the first icon on the results page")
    public void clickResultsIcon() {
        wait.until(ExpectedConditions.presenceOfElementLocated(RESULTS_ICON));
        safeClick(RESULTS_ICON);
    }

    @When("I sort the results by {string}")
    public void sortResultsBy(String option) {
        safeClick(SORT_DROPDOWN);
        By opt = By.xpath("//span[normalize-space()='" + option + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(opt));
        safeClick(opt);
        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
    }

    @When("I open the product {string}")
    public void openProduct(String name) {
        By product = By.xpath("//img[contains(@alt,'" + name + "')]");
        int tabsBefore = driver.getWindowHandles().size();
        safeClick(product);

        if (driver.getWindowHandles().size() > tabsBefore) {
            for (String h : driver.getWindowHandles()) driver.switchTo().window(h);
        }
    }

    @Then("I print the product page details")
    public void printProductDetails() {
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
        System.out.println("Product page URL   : " + driver.getCurrentUrl());
        System.out.println("Product page title : " + driver.getTitle());
        Assert.assertTrue(driver.getCurrentUrl().contains("/product/"),
                "Did not land on a product page: " + driver.getCurrentUrl());
    }
}