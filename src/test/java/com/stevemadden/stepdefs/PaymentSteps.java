package com.stevemadden.stepdefs;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.en.Then;

public class PaymentSteps {
	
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
	 
	 @Then("the cart page should not collect card details")
	    public void noCardFields() {
	        By card = By.xpath("//input[contains(translate(@name,'CARD','card'),'card')"
	                + " or contains(@autocomplete,'cc-')"
	                + " or contains(translate(@placeholder,'CARD','card'),'card number')]");
	        Assert.assertTrue(d().findElements(card).isEmpty(),
	                "Card input fields found on the cart page");
	    }
	 
	 @Then("clicking checkout as a guest should lead to the login page")
	    public void checkoutToLogin() {
	        By checkout = By.xpath("//button[normalize-space()='CHECKOUT']");
	        for (int i = 0; i < 4; i++) {
	            try {
	                WebElement b = new WebDriverWait(d(), Duration.ofSeconds(20))
	                        .until(ExpectedConditions.presenceOfElementLocated(checkout));
	                ((JavascriptExecutor) d()).executeScript(
	                        "arguments[0].scrollIntoView({block:'center'});", b);
	                ((JavascriptExecutor) d()).executeScript("arguments[0].click();", b);
	                break;
	            } catch (StaleElementReferenceException e) {
	                pause(800);
	            }
	        }
	        new WebDriverWait(d(), Duration.ofSeconds(20))
	                .until(dr -> dr.getCurrentUrl().contains("/auth/login"));
	        System.out.println("After checkout URL: " + d().getCurrentUrl());
	    }

	 
	 @Then("the login redirect should point back to the cart")
	    public void redirectToCart() {
	        String url = d().getCurrentUrl();
	        Assert.assertTrue(url.contains("redirectUrl="), "No redirectUrl on login page: " + url);
	        String decoded = URLDecoder.decode(url, StandardCharsets.UTF_8);
	        Assert.assertTrue(decoded.contains("/cart/bag"),
	                "Login redirect does not return to the cart: " + decoded);
	    }
	 
	 @Then("the current page should use HTTPS")
	    public void usesHttps() {
	        Assert.assertTrue(d().getCurrentUrl().startsWith("https://"),
	                "Page is not HTTPS: " + d().getCurrentUrl());
	    }

}
