package com.stevemadden.stepdefs;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class GiftingSteps {

    private static final By PRICE_SPANS = By.xpath("//span[contains(@dir,'ltr')]");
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

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) d()).executeScript("arguments[0].click();", el);
    }

    private void click(By by) {
        WebElement el = waitFor(by);
        ((JavascriptExecutor) d()).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", el);
        try {
            new WebDriverWait(d(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(el)).click();
        } catch (Exception e) {
            jsClick(el);
        }
        pause(800);
    }

    private String bodyText() {
        return d().findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
    }

    private List<String> visiblePriceTexts() {
        List<String> out = new ArrayList<>();
        for (WebElement s : d().findElements(PRICE_SPANS)) {
            String t = s.getText().trim();
            if (t.contains(RUPEE)) {
                out.add(t);
            }
        }
        return out;
    }

    private double toNumber(String text) {
        Matcher m = Pattern.compile("[\\d,]+(\\.\\d+)?").matcher(text);
        if (!m.find()) {
            return -1;
        }
        return Double.parseDouble(m.group().replace(",", ""));
    }

    @When("I hover over GIFTING in the header")
    public void hoverGifting() {
        WebElement gifting = new WebDriverWait(d(), Duration.ofSeconds(25))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//span[@title='GIFTING']")));
        new Actions(d()).moveToElement(gifting).pause(Duration.ofMillis(800)).perform();
        pause(800);
    }

    @When("I click the GIFT SETS menu option")
    public void clickGiftSets() {
        By giftSets = By.xpath("//p[@class='FzxQe'][normalize-space()='GIFT SETS']");
        WebElement gs = new WebDriverWait(d(), Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftSets));
        new Actions(d()).moveToElement(gs).pause(Duration.ofMillis(300)).perform();
        try {
            gs.click();
        } catch (Exception e) {
            jsClick(gs);
        }
        pause(3000);
    }

    @Then("I verify the Gift Sets listing page is displayed")
    public void verifyGiftSetsPage() {
        new WebDriverWait(d(), Duration.ofSeconds(20)).until(dr ->
                dr.getCurrentUrl().toLowerCase(Locale.ROOT).contains("gift")
                        || dr.getPageSource().toUpperCase(Locale.ROOT).contains("GIFT SETS"));
        String url = d().getCurrentUrl().toLowerCase(Locale.ROOT);
        Assert.assertTrue(url.contains("gift") || bodyText().contains("gift sets"),
                "Gift Sets page not displayed. URL: " + d().getCurrentUrl());
        Assert.assertFalse(d().getTitle().toLowerCase(Locale.ROOT).contains("not found"),
                "Page title indicates an error page: " + d().getTitle());
    }

    @When("I expand View More in the left filter pane")
    public void clickViewMore() {
        click(By.xpath("//span[contains(text(),'View More')]"));
    }

    @When("I select the Champagne filter")
    public void selectChampagne() {
        click(By.xpath("//div[normalize-space()='Champagne']"));
        pause(4000);
    }

    @Then("I verify the Champagne filter is applied")
    public void verifyChampagneApplied() {
        new WebDriverWait(d(), Duration.ofSeconds(15)).until(dr ->
                dr.getCurrentUrl().toLowerCase(Locale.ROOT).contains("champagne")
                        || !dr.findElements(By.xpath(
                                "//*[normalize-space()='Champagne']")).isEmpty());
        boolean inUrl = d().getCurrentUrl().toLowerCase(Locale.ROOT).contains("champagne");
        Assert.assertTrue(inUrl || bodyText().contains("champagne"),
                "Champagne filter not reflected in URL or page. URL: " + d().getCurrentUrl());
    }

    @Then("I verify gift set results are displayed")
    public void verifyResultsDisplayed() {
        new WebDriverWait(d(), Duration.ofSeconds(20)).until(dr -> !visiblePriceTexts().isEmpty());
        List<String> prices = visiblePriceTexts();

        Assert.assertTrue(prices.size() > 0, "No gift set prices displayed after applying filter");
        for (String p : prices) {
            Assert.assertTrue(toNumber(p) > 0, "Invalid price value: '" + p + "'");
        }
        Assert.assertFalse(bodyText().contains("no products found"),
                "Page shows a 'no products found' message");

        System.out.println("Verified " + prices.size() + " priced results displayed.");
    }

    @Then("I print the prices of the filtered gift products")
    public void printPrices() {
        waitFor(PRICE_SPANS);
        List<String> all = new ArrayList<>();
        List<String> prices = new ArrayList<>();
        for (WebElement s : d().findElements(PRICE_SPANS)) {
            String t = s.getText().trim();
            if (t.isEmpty()) {
                continue;
            }
            all.add(t);
            if (t.contains(RUPEE)) {
                prices.add(t);
            }
        }

        System.out.println("===== FILTERED GIFT SET PRICES =====");
        System.out.println("URL: " + d().getCurrentUrl());
        System.out.println("Elements matched (dir=ltr): " + all.size());
        System.out.println("Price values found: " + prices.size());
        for (int i = 0; i < prices.size(); i++) {
            System.out.println((i + 1) + ". " + prices.get(i));
        }
        System.out.println("===== END PRICES =====");

        Assert.assertFalse(prices.isEmpty(),
                "No rupee prices found after applying the Champagne filter. Raw values: " + all);
    }
}