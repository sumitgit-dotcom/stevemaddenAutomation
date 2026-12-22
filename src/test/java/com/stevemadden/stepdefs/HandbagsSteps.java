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
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import java.util.ArrayList;
import java.util.List;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class HandbagsSteps {
	
	 private static final By HANDBAGS_MENU = By.xpath("//span[@title='HANDBAGS']");
	    private static final By SHOP_ALL = By.xpath(
	            "//a[@href='/collection/all-handbags']//p[@class='SjS6A'][normalize-space()='SHOP ALL']");
	    private static final By FILTER_ICON = By.xpath(
	            "//body/div[@id='app']/div[@class='fdk-theme-outlet']"
	            + "/div[@id='dy__stevemadden-collection_listing']/div/div"
	            + "/div[@id='section_69c55c9e27cdf3d4ab2bf640']"
	            + "/div[@class='margin0auto basePageContainer']/div[@class='xkOUK']"
	            + "/div[@class='EopPP']/div[@class='F0cL5 ']/div[3]/div[1]/div[1]//*[name()='svg']");
	    private static final By HANDBAGS_OPTION = By.xpath("//div[normalize-space()='Handbags']");
	    private static final By SECOND_VALUE = By.xpath(
	            "//div[3]//div[2]//div[1]//div[1]//div[1]//ul[1]//li[2]//div[1]//div[2]");
	    private static final By PRODUCT_LINKS = By.xpath("//a[contains(@href,'/product/')]");
	    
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
	        pause(1500);
	    }

	    
	    
	    private Set<String> productHrefs() {
	        Set<String> hrefs = new LinkedHashSet<>();
	        for (WebElement a : d().findElements(PRODUCT_LINKS)) {
	            try {
	                String h = a.getAttribute("href");
	                if (h != null && !h.isEmpty()) {
	                    hrefs.add(h.split("\\?")[0]);
	                }
	            } catch (Exception ignored) {
	                // stale element while page re-renders
	            }
	        }
	        return hrefs;
	    }
	    
	    
	    @When("I hover over HANDBAGS in the header")
	    public void hoverHandbags() {
	        WebElement m = new WebDriverWait(d(), Duration.ofSeconds(25))
	                .until(ExpectedConditions.visibilityOfElementLocated(HANDBAGS_MENU));
	        new Actions(d()).moveToElement(m).pause(Duration.ofMillis(800)).perform();
	        pause(800);
	    }
	    
	    
	    @When("I click SHOP ALL under all handbags")
	    public void clickShopAll() {
	        WebElement s = new WebDriverWait(d(), Duration.ofSeconds(15))
	                .until(ExpectedConditions.visibilityOfElementLocated(SHOP_ALL));
	        new Actions(d()).moveToElement(s).pause(Duration.ofMillis(300)).perform();
	        try {
	            s.click();
	        } catch (Exception e) {
	            ((JavascriptExecutor) d()).executeScript("arguments[0].click();", s);
	        }
	        pause(3000);
	    }
	    
	    @When("I open the filter control on the handbags listing")
	    public void openFilter() {
	        click(FILTER_ICON);
	    }
	    
	    @When("I choose the Handbags filter option")
	    public void chooseHandbags() {
	        click(HANDBAGS_OPTION);
	    }
	    
	    @When("I choose the second filter value in the list")
	    public void chooseSecondValue() {
	        pause(2000);

	        WebElement target = null;
	        for (WebElement e : d().findElements(SECOND_VALUE)) {
	            try {
	                if (e.isDisplayed()) {
	                    target = e;
	                    break;
	                }
	            } catch (Exception ignored) {
	                // stale, try next
	            }
	        }

	        if (target == null) {
	            List<WebElement> items = visibleListItems();
	            System.out.println("===== FILTER LIST ITEMS (fallback) =====");
	            for (int i = 0; i < items.size(); i++) {
	                System.out.println((i + 1) + ". " + items.get(i).getText().replace("\n", " | "));
	            }
	            System.out.println("===== END FILTER LIST =====");
	            Assert.assertTrue(items.size() >= 2,
	                    "Original XPath not found and fewer than 2 visible list items. URL: " + d().getCurrentUrl());
	            target = items.get(1);
	        }

	        ((JavascriptExecutor) d()).executeScript(
	                "arguments[0].scrollIntoView({block:'center'});", target);
	        try {
	            target.click();
	        } catch (Exception e) {
	            ((JavascriptExecutor) d()).executeScript("arguments[0].click();", target);
	        }
	        pause(4000);
	    }

	    @SuppressWarnings("unchecked")
	    private List<WebElement> visibleListItems() {
	        List<Object> raw = (List<Object>) ((JavascriptExecutor) d()).executeScript(
	                "var out=[];document.querySelectorAll('ul li').forEach(function(li){"
	                + "if(li.closest('header,footer,nav'))return;"
	                + "var r=li.getBoundingClientRect();"
	                + "if(r.width>0&&r.height>0&&li.innerText.trim().length>0)out.push(li);});"
	                + "return out;");
	        List<WebElement> list = new ArrayList<>();
	        for (Object o : raw) {
	            list.add((WebElement) o);
	        }
	        return list;
	    }
	    
	    @Then("I print the total number of products after the filter")
	    public void printCount() {
	        waitFor(PRODUCT_LINKS);
	        
	        
	        int stable = 0;
	        int last = -1;
	        for (int i = 0; i < 30 && stable < 3; i++) {
	            ((JavascriptExecutor) d()).executeScript("window.scrollTo(0, document.body.scrollHeight);");
	            pause(1500);
	            int now = productHrefs().size();
	            stable = (now == last) ? stable + 1 : 0;
	            last = now;
	        }
	        
	        int unique = productHrefs().size();

	        
	        String body = d().findElement(By.tagName("body")).getText();
	        String shown = "not found";
	        Matcher m = Pattern.compile("(\\d+)\\s*(products?|items?|results?)", Pattern.CASE_INSENSITIVE).matcher(body);
	        if (m.find()) {
	            shown = m.group(0).toLowerCase(Locale.ROOT);
	        }
	        
	        
	        System.out.println("===== HANDBAGS PRODUCT COUNT =====");
	        System.out.println("URL: " + d().getCurrentUrl());
	        System.out.println("Unique product links loaded: " + unique);
	        System.out.println("Count text shown on page: " + shown);
	        System.out.println("===== END COUNT =====");

	        Assert.assertTrue(unique > 0, "No products found after applying the handbags filter");
	    }

}
