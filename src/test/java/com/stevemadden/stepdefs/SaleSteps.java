package com.stevemadden.stepdefs;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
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

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class SaleSteps {
	
	 private WebDriver d() {
	        return HomePageSteps.getDriver();
	    }
	 
	 private WebElement waitFor(By by) {
	        return new WebDriverWait(d(), Duration.ofSeconds(25))
	                .until(ExpectedConditions.presenceOfElementLocated(by));
	    }
	 private void click(By by) {
	        WebElement el = waitFor(by);
	        ((JavascriptExecutor) d()).executeScript(
	                "arguments[0].scrollIntoView({block:'center'});", el);
	        try {
	            new WebDriverWait(d(), Duration.ofSeconds(5))
	                    .until(ExpectedConditions.elementToBeClickable(el)).click();
	        } catch (Exception e) {
	            ((JavascriptExecutor) d()).executeScript("arguments[0].click();", el);
	        }
	        pause(800);
	    }
	 
	 private void pause(long ms) {
	        try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
	    }
	 
	 @When("I open SALE from the header")
	    public void openSale() {
	        click(By.xpath("//span[@title='SALE']"));
	    }
	 
	 @When("I expand the Gender filter")
	    public void expandGender() {
	        click(By.xpath("//p[normalize-space()='Gender']"));
	    }
	 
	 @When("I select the Gender filter option")
	    public void selectGenderOption() {
	        click(By.xpath("//div[contains(@class,'G6Bkl')]//div[5]//div[2]//div[1]//div[1]//div[1]//ul[1]"
	                + "//li[2]//div[1]//div[1]//*[name()='svg']"));
	        pause(3000);
	    }
	 
	 @Then("I print the total sale products count")
	    public void printCount() {
	        WebElement h = waitFor(By.xpath("//h2[normalize-space()='ALL SALE PRODUCTS']"));
	        String headingText = h.getText().trim();
	        String parentText = h.findElement(By.xpath("./..")).getText().replace("\n", " ").trim();
	        Matcher m = Pattern.compile("(\\d[\\d,]*)\\s*(?:products?|items?|results?)",
	                Pattern.CASE_INSENSITIVE).matcher(parentText);
	        String count = m.find() ? m.group(1) : "not found in heading area";
	        System.out.println("Heading: " + headingText);
	        System.out.println("Heading area text: " + parentText);
	        System.out.println("TOTAL PRODUCTS: " + count);
	    }
	 
	 
	 @When("I sort sale products by New Arrivals")
	    public void sortNewArrivals() {
	        click(By.xpath("//span[contains(@class,'sort__selectedSort___sfGCX')]"));
	        click(By.xpath("//span[normalize-space()='New Arrivals']"));
	        pause(3000);
	    }
	 
	 @When("I open the sale product {string}")
	    public void openProduct(String alt) {
	        By img = By.xpath("//img[@alt='" + alt + "']");
	        JavascriptExecutor js = (JavascriptExecutor) d();
	        for (int i = 0; i < 15 && d().findElements(img).isEmpty(); i++) {
	            js.executeScript("window.scrollBy(0, 1200);");
	            pause(900);
	        }
	        
	        Assert.assertFalse(d().findElements(img).isEmpty(), "Product image not found: " + alt);
	        
	        Set<String> before = d().getWindowHandles();
	        click(img);
	        pause(1500);
	        Set<String> after = d().getWindowHandles();
	        after.removeAll(before);
	        if (!after.isEmpty()) {
	            d().switchTo().window(after.iterator().next());
	        }
	        new WebDriverWait(d(), Duration.ofSeconds(25))
	                .until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));
	    }

	 @Then("I print all product details")
	    public void printDetails() {
	        System.out.println("===== PRODUCT DETAILS =====");
	        System.out.println("URL: " + d().getCurrentUrl());
	        System.out.println("Page title: " + d().getTitle());

	        for (WebElement h : d().findElements(By.xpath("//h1 | //h2 | //h3"))) {
	            String t = h.getText().trim();
	            if (!t.isEmpty()) System.out.println(h.getTagName().toUpperCase() + ": " + t);
	        }

	        
	        Set<String> prices = new LinkedHashSet<>();
	        for (WebElement e : d().findElements(By.xpath("//*[contains(text(),'\u20B9') or contains(text(),'Rs')]"))) {
	            String t = e.getText().trim();
	            if (!t.isEmpty() && t.length() < 60) prices.add(t);
	        }
	        System.out.println("Prices/discount: " + prices);
	        
	        Set<String> buttons = new LinkedHashSet<>();
	        for (WebElement b : d().findElements(By.xpath("//button"))) {
	            String t = b.getText().trim();
	            if (!t.isEmpty() && t.length() < 40) buttons.add(t);
	        }
	        System.out.println("Buttons/sizes: " + buttons);
	        
	        List<WebElement> imgs = d().findElements(By.xpath("//img[@alt]"));
	        System.out.println("Product images: " + imgs.size());
	        
	        System.out.println("--- Page text ---");
	        String body = d().findElement(By.tagName("body")).getText();
	        int shown = 0;
	        for (String line : body.split("\\r?\\n")) {
	            String t = line.trim();
	            if (!t.isEmpty() && shown++ < 120) System.out.println(t);
	        }
	        System.out.println("===== END PRODUCT DETAILS =====");
	        
	        Assert.assertTrue(!d().findElements(By.tagName("h1")).isEmpty(), "No product title found");
	    }

}
