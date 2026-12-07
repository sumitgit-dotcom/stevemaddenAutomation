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
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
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

    private WebDriver driver;
    private WebDriverWait wait;
    private final Set<String> links = new LinkedHashSet<>();

    @Before
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--remote-allow-origins=*");
        // options.addArguments("--headless=new");   // uncomment for no browser window
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Given("I open the Steve Madden home page")
    public void openHome() {
        driver.get(URL);
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a[href]")));
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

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

    @After
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}