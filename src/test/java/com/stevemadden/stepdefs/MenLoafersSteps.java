package com.stevemadden.stepdefs;
import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.TimeoutException;
import org.testng.Assert;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class MenLoafersSteps {
	
	private static final String PRODUCT = "Garrickk Black Patent Tie-Ups & Dress Loafers";
    private static final String RUPEE = "\u20B9";
    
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
    
    
    private WebElement waitFor(By by) {
        return new WebDriverWait(d(), Duration.ofSeconds(25))
                .until(ExpectedConditions.presenceOfElementLocated(by));
    }

    
    private WebElement scrollTo(By by) {
        for (int i = 0; i < 20; i++) {
            try {
                for (WebElement e : d().findElements(by)) {
                    if (e.isDisplayed()) {
                        return e;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // retry
            }
            ((JavascriptExecutor) d()).executeScript("window.scrollBy(0, 700);");
            pause(500);
        }
        return waitFor(by);
    }
    
    private void click(By by) {
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                WebElement el = scrollTo(by);
                ((JavascriptExecutor) d()).executeScript(
                        "arguments[0].scrollIntoView({block:'center'});", el);
                try {
                    new WebDriverWait(d(), Duration.ofSeconds(5))
                            .until(ExpectedConditions.elementToBeClickable(by)).click();
                } catch (StaleElementReferenceException e) {
                    throw e;
                } catch (Exception e) {
                    ((JavascriptExecutor) d()).executeScript(
                            "arguments[0].click();", d().findElement(by));
                }
                pause(1500);
                return;
            } catch (StaleElementReferenceException e) {
                pause(800);
            }
        }
        Assert.fail("Element kept going stale: " + by);
    }

    
    
    private String body() {
        return d().findElement(By.tagName("body")).getText();
    }
    
    @Given("I launch the Steve Madden site for the loafers flow")
    public void launch() {
        d().get("https://stevemadden.in/");
        new WebDriverWait(d(), Duration.ofSeconds(30)).until(dr ->
                ((JavascriptExecutor) dr).executeScript("return document.readyState").equals("complete"));
        pause(2500);
    }
    
    @When("I hover over the MEN menu")
    public void hoverMen() {
        By men = By.xpath("//span[@title='MEN']");
        By link = By.xpath("//p[@class='SjS6A'][normalize-space()='TIE-UPS & DRESS LOAFERS']");
        for (int i = 0; i < 4; i++) {
            WebElement m = waitFor(men);
            Actions a = new Actions(d());
            a.moveToElement(m).pause(Duration.ofMillis(300)).moveByOffset(2, 2).perform();
            try {
                new WebDriverWait(d(), Duration.ofSeconds(4))
                        .until(ExpectedConditions.visibilityOfElementLocated(link));
                return;
            } catch (TimeoutException e) {
                ((JavascriptExecutor) d()).executeScript(
                        "['mouseover','mouseenter','mousemove'].forEach(t =>"
                        + " arguments[0].dispatchEvent(new MouseEvent(t,{bubbles:true})));", m);
                pause(800);
            }
        }
    }
    
    @When("I open the Tie-Ups and Dress Loafers collection")
    public void openLoafers() {
        By link = By.xpath("//p[@class='SjS6A'][normalize-space()='TIE-UPS & DRESS LOAFERS']");
        new WebDriverWait(d(), Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(link));
        click(link);
        pause(2500);
        System.out.println("Collection URL: " + d().getCurrentUrl());
    }
    
    @When("I expand the Colour filter and pick the second colour")
    public void colourFilter() {
        click(By.xpath("//p[normalize-space()='Colour']"));
        pause(1000);
        click(By.xpath("//div[contains(@class,'EopPP')]//div[5]//div[2]//div[1]//div[1]//div[1]//ul[1]//li[2]//div[1]//div[1]//*[name()='svg']"));
        pause(3000);
    }
    
    @When("I open the Garrickk Black Patent loafers product")
    public void openProduct() {
        click(By.xpath("//h5[normalize-space()='" + PRODUCT + "']"));
        new WebDriverWait(d(), Duration.ofSeconds(20))
                .until(dr -> dr.getCurrentUrl().contains("/product/"));
        pause(2000);
        System.out.println("Product URL: " + d().getCurrentUrl());
    }

    
    @When("I open the bag from the header icon")
    public void openBag() {
        click(By.xpath("//div[contains(@class,'JZxNB usycP F7EX7')]//span[contains(@class,'qgsuI')]//*[name()='svg']"));
        new WebDriverWait(d(), Duration.ofSeconds(20)).until(dr ->
                body().toUpperCase(Locale.ROOT).contains("PRICE SUMMARY"));
        pause(1000);
    }

    
    @Then("I print the cart price summary")
    public void printSummary() {
        String text = body();
        int start = text.toUpperCase(Locale.ROOT).indexOf("PRICE SUMMARY");
        Assert.assertTrue(start >= 0, "PRICE SUMMARY not found on the cart page");
        int end = text.indexOf("CHECKOUT", start);
        String summary = text.substring(start, end > start ? end : text.length());
        System.out.println("Cart URL: " + d().getCurrentUrl());
        System.out.println("===== PRICE SUMMARY =====");
        for (String line : summary.split("\\r?\\n")) {
            if (!line.trim().isEmpty()) {
                System.out.println(line.trim().replace(RUPEE, "Rs."));
            }
        }
        System.out.println("===== END PRICE SUMMARY =====");
        Assert.assertTrue(text.toLowerCase(Locale.ROOT).contains("garrickk"),
                "Garrickk loafers not found in the cart");
        Assert.assertTrue(text.contains("12"), "Size 12 not shown in the cart");
    }
    
    @Then("I click checkout")
    public void checkout() {
        click(By.xpath("//button[normalize-space()='CHECKOUT']"));
        pause(3000);
        System.out.println("After checkout click URL: " + d().getCurrentUrl());
    }

}
