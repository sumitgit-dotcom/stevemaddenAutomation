package com.stevemadden.stepdefs;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class SizeChartSteps {
	
	 private static final String URL =
	            "https://stevemadden.in/product/steve-madden-goldie-eau-de-parfum-30ml-96264649?size=30ML";
	    private static String originalWindow;
	    private static Set<String> handlesBefore;
	    
	    private WebDriver d() {
	        return HomePageSteps.getDriver();
	    }
	    
	    private void pause(long ms) {
	        try {
	            Thread.sleep(ms);
	        } catch (InterruptedException e) {
	            Thread.currentThread().interrupt();
	        }
	    }
	    
	    private void click(By by) {
	        WebElement el = new WebDriverWait(d(), Duration.ofSeconds(25))
	                .until(ExpectedConditions.presenceOfElementLocated(by));
	        ((JavascriptExecutor) d()).executeScript(
	                "arguments[0].scrollIntoView({block:'center'});", el);
	        try {
	            new WebDriverWait(d(), Duration.ofSeconds(5))
	                    .until(ExpectedConditions.elementToBeClickable(el)).click();
	        } catch (Exception e) {
	            ((JavascriptExecutor) d()).executeScript("arguments[0].click();", el);
	        }
	        pause(1000);
	    }
	    
	    @Given("I open the Goldie perfume product page")
	    public void openProduct() {
	        d().get(URL);
	        new WebDriverWait(d(), Duration.ofSeconds(30)).until(dr ->
	                ((JavascriptExecutor) dr).executeScript("return document.readyState")
	                        .equals("complete"));
	        pause(2000);
	    }
	    
	    @When("I click SIZE CHART on the product page")
	    public void clickSizeChart() {
	        click(By.xpath("//span[normalize-space()='SIZE CHART']"));
	    }
	    
	    @When("I click How to measure")
	    public void clickHowToMeasure() {
	        click(By.xpath("//button[normalize-space()='How to measure']"));
	    }

	    
	    @When("I click the contact link in the measure pop-up")
	    public void clickContactLink() {
	        originalWindow = d().getWindowHandle();
	        handlesBefore = d().getWindowHandles();
	        click(By.xpath("(//div[@class='LA94q']//a)[1]"));
	    }
	    
	    @Then("I print the customer care number and email id from the new tab")
	    public void printContacts() {
	        try {
	            new WebDriverWait(d(), Duration.ofSeconds(10))
	                    .until(dr -> dr.getWindowHandles().size() > handlesBefore.size());
	        } catch (Exception ignored) {
	            // link may have opened in the same tab
	        }
	        for (String h : d().getWindowHandles()) {
	            if (!handlesBefore.contains(h)) {
	                d().switchTo().window(h);
	                break;
	            }
	        }
	        
	        
	        new WebDriverWait(d(), Duration.ofSeconds(30)).until(dr ->
            ((JavascriptExecutor) dr).executeScript("return document.readyState")
                    .equals("complete"));
    pause(2000);

    
    String body = d().findElement(By.tagName("body")).getText();
    Set<String> emails = new LinkedHashSet<>();
    Matcher em = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}").matcher(body);
    while (em.find()) {
        emails.add(em.group());
    }
    for (WebElement a : d().findElements(By.xpath("//a[starts-with(@href,'mailto:')]"))) {
        String h = a.getAttribute("href");
        if (h != null) {
            emails.add(h.replace("mailto:", "").split("\\?")[0].trim());
        }
    }
    
    
    Set<String> phones = new LinkedHashSet<>();
    Matcher ph = Pattern.compile("(\\+?\\d[\\d\\s\\-]{8,}\\d)").matcher(body);
    while (ph.find()) {
        phones.add(ph.group().trim());
    }
    for (WebElement a : d().findElements(By.xpath("//a[starts-with(@href,'tel:')]"))) {
        String h = a.getAttribute("href");
        if (h != null) {
            phones.add(h.replace("tel:", "").trim());
        }
    }
    
    
    System.out.println("===== CONTACT DETAILS =====");
    System.out.println("New tab URL: " + d().getCurrentUrl());
    for (String line : body.split("\\r?\\n")) {
        String l = line.toLowerCase(Locale.ROOT);
        if (l.contains("customer care") || l.contains("email") || l.contains("call")
                || l.contains("contact") || l.contains("@")) {
            System.out.println("Line: " + line.trim());
        }
    }
    
    
    System.out.println("Phone number(s): " + phones);
    System.out.println("Email id(s): " + emails);
    System.out.println("===== END CONTACT DETAILS =====");
    
    if (!d().getWindowHandle().equals(originalWindow)) {
        d().close();
        d().switchTo().window(originalWindow);
    }
    
    Assert.assertFalse(emails.isEmpty(), "No email id found on the new tab");
    Assert.assertFalse(phones.isEmpty(), "No customer care number found on the new tab");
}

}
