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

    private static final By NEW_AND_NOW = By.xpath("//span[@title='NEW & NOW']");
    private static final By LISTING_ICON = By.xpath(
        "//div[@class='fdk-theme-outlet']//div[2]//div[2]//div[1]//div[1]//div[1]//ul[1]//li[2]//div[1]//div[1]//*[name()='svg']");
    private static final By ITEM_COUNT = By.xpath("//span[contains(@class,'LAL6J')]");
    private static final By OTP_ELEMENT = By.xpath(
        "//input[@autocomplete='one-time-code']"
      + " | //input[contains(translate(@placeholder,'otp','OTP'),'OTP')]"
      + " | //input[contains(translate(@aria-label,'otp','OTP'),'OTP')]"
      + " | //button[normalize-space()='VERIFY' or normalize-space()='Verify']");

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

    // ---------- TC01: all links ----------

    @SuppressWarnings("unchecked")
    @When("I collect all clickable links")
    public void collectLinks() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        List<Map<String, String>> data = (List<Map<String, String>>) js.executeScript(
            "return Array.from(document.querySelectorAll('a[href]')).map(a => ({"
          + "text: (a.innerText || a.getAttribute('aria-label') || a.title || '').trim(),"
          + "href: a.href}));");

        for (Map<String, String> m : data) {
            String href = m.get("href");
            if (href != null && !href.isEmpty() && !href.startsWith("javascript")) {
                String text = m.get("text");
                if (text == null || text.isEmpty()) text = "[no text]";
                links.add(text.replaceAll("\\s+", " ") + " -> " + href);
            }
        }
    }

    @Then("I print the links")
    public void printLinks() throws IOException {
        Assert.assertFalse(links.isEmpty(), "No links were found on the page");
        System.out.println("Total clickable links: " + links.size());
        links.forEach(System.out::println);
        Files.write(Paths.get("target", "links.txt"), links, StandardCharsets.UTF_8);
    }

    // ---------- TC02: mobile login ----------

    @When("I click the first link in the header")
    public void clickHeaderLink() {
        safeClick(By.xpath("//div[@class='_VrOM']//a[1]"));
    }

    @When("I enter mobile number {string}")
    public void enterMobile(String number) {
        By phone = By.xpath("//input[@id=':r0:']");
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(phone));
        input.click();
        input.clear();
        input.sendKeys(number);
        enteredValue = input.getAttribute("value");
    }

    @When("I accept the terms and privacy checkbox")
    public void acceptTerms() {
        By box = By.xpath("//input[@aria-label='resource.common.terms_and_privacy']");
        safeClick(box);
        checkboxSelected = driver.findElement(box).isSelected();
    }

    @When("I click the GET OTP button")
    public void clickGetOtp() {
        By otp = By.xpath("//button[normalize-space()='GET OTP']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(otp));
        wait.until(ExpectedConditions.elementToBeClickable(otp));
        safeClick(otp);
        otpClicked = true;
    }

    @Then("I wait for the OTP element to appear")
    public void waitForOtpElement() {
        WebDriverWait otpWait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebElement otp = otpWait.until(ExpectedConditions.visibilityOfElementLocated(OTP_ELEMENT));
        otpScreenText = otp.getText().trim();
        if (otpScreenText.isEmpty()) otpScreenText = String.valueOf(otp.getAttribute("placeholder"));
        System.out.println("OTP element displayed : " + otp.isDisplayed());
        System.out.println("OTP element text      : " + otpScreenText);
    }

    @Then("I print the result")
    public void printResult() {
        String digitsOnly = enteredValue.replaceAll("\\D", "");
        System.out.println("Mobile number entered : " + enteredValue + " (digits: " + digitsOnly + ")");
        System.out.println("Terms checkbox ticked : " + checkboxSelected);
        System.out.println("GET OTP clicked       : " + otpClicked);
        System.out.println("OTP screen text       : " + otpScreenText);
        System.out.println("Current URL           : " + driver.getCurrentUrl());
        System.out.println("Page title            : " + driver.getTitle());
        Assert.assertEquals(digitsOnly, "8871220199", "Mobile number was not entered correctly");
        Assert.assertTrue(checkboxSelected, "Terms checkbox is not ticked");
        Assert.assertTrue(otpClicked, "GET OTP was not clicked");
    }

    // ---------- TC03: New & Now ----------

    @When("I click NEW and NOW in the header")
    public void clickNewAndNow() {
        safeClick(NEW_AND_NOW);
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    @When("I click the icon on the listing page")
    public void clickListingIcon() {
        wait.until(ExpectedConditions.presenceOfElementLocated(LISTING_ICON));
        safeClick(LISTING_ICON);
    }

    @Then("I print the total number of items")
    public void printTotalItems() {
        wait.until(d -> {
            for (WebElement e : d.findElements(ITEM_COUNT)) {
                if (e.isDisplayed() && e.getText().matches(".*\\d+.*")) return true;
            }
            return false;
        });

        for (WebElement e : driver.findElements(ITEM_COUNT)) {
            String t = e.getText().trim();
            if (e.isDisplayed() && t.matches(".*\\d+.*")) {
                itemCountText = t;
                totalItems = Integer.parseInt(t.replaceAll("\\D", ""));
                break;
            }
        }

        System.out.println("Page URL        : " + driver.getCurrentUrl());
        System.out.println("Item count text : " + itemCountText);
        System.out.println("Total items     : " + totalItems);
        Assert.assertTrue(totalItems >= 0, "Could not read the item count");
    }

    // ---------- TC04: search, sort, open product ----------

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