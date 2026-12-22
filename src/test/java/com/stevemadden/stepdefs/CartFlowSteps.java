package com.stevemadden.stepdefs;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class CartFlowSteps {

    private static final String URL = "https://stevemadden.in/collection/women-all";
    private static final String ALT = "STEVE MADDEN | Madden NYC Giia-Mn Blue Sneakers";
    private static final String NAME = "Madden NYC Giia-Mn Blue Sneakers";
    private static final String RUPEE = "\u20B9";

    private static String size;
    private static List<Double> pdpPrices = new ArrayList<>();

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

    private void click(WebElement el) {
        ((JavascriptExecutor) d()).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", el);
        try {
            new WebDriverWait(d(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(el)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) d()).executeScript("arguments[0].click();", el);
        }
        pause(1200);
    }

    private void click(By by) {
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                WebElement el = waitFor(by);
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
                pause(1200);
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

    private String safe(String s) {
        return s.replace(RUPEE, "Rs.");
    }

    private double toNumber(String s) {
        return Double.parseDouble(s.replace(",", ""));
    }

    private List<Double> rupeeValues(String text) {
        List<Double> out = new ArrayList<>();
        Matcher m = Pattern.compile(RUPEE + "\\s*([\\d,]+(?:\\.\\d+)?)").matcher(text);
        while (m.find()) {
            out.add(toNumber(m.group(1)));
        }
        return out;
    }

    private Double findAmount(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? toNumber(m.group(1)) : null;
    }

    @Given("I open the women all collection page")
    public void openCollection() {
        d().get(URL);
        new WebDriverWait(d(), Duration.ofSeconds(30)).until(dr ->
                ((JavascriptExecutor) dr).executeScript("return document.readyState").equals("complete"));
        pause(2000);
    }

    @When("I open the Giia-Mn Blue Sneakers product")
    public void openProduct() {
        By img = By.xpath("//img[@alt='" + ALT + "']");
        waitFor(img);
        pause(2000);
        click(img);
        new WebDriverWait(d(), Duration.ofSeconds(20))
                .until(dr -> dr.getCurrentUrl().contains("/product/"));
        pause(2000);
        pdpPrices = rupeeValues(body());
        System.out.println("Product page URL: " + d().getCurrentUrl());
        System.out.println("Prices seen on product page: " + pdpPrices);
    }

    @When("I select shoe size {int}")
    public void selectSize(int s) {
        size = String.valueOf(s);
        click(By.xpath("//button[normalize-space()='" + size + "']"));
    }

    @When("I check delivery time for pincode {string}")
    public void checkDelivery(String pin) {
        WebElement input = waitFor(By.xpath("//input[@placeholder='Check delivery time']"));
        click(input);
        input.clear();
        input.sendKeys(pin);
        click(By.xpath("//span[@class='PXy8r']"));
        pause(3000);
        System.out.println("===== DELIVERY INFO =====");
        for (String line : body().split("\\r?\\n")) {
            String l = line.toLowerCase(Locale.ROOT);
            if (l.contains(pin) || l.contains("deliver")) {
                System.out.println(safe(line.trim()));
            }
        }
        System.out.println("===== END DELIVERY INFO =====");
    }

    @When("I add the product to the cart")
    public void addToCart() {
        By by = By.xpath("//div[@class='IofJ5']//button[@type='button']");
        waitFor(by);
        WebElement target = null;
        for (WebElement b : d().findElements(by)) {
            try {
                if (b.isDisplayed() && b.getText().toLowerCase(Locale.ROOT).contains("add")) {
                    target = b;
                    break;
                }
            } catch (StaleElementReferenceException ignored) {
                // try next
            }
        }
        if (target == null) {
            for (WebElement b : d().findElements(by)) {
                if (b.isDisplayed()) {
                    target = b;
                    break;
                }
            }
        }
        Assert.assertNotNull(target, "Add to cart button not found");
        System.out.println("Clicking button: " + target.getText().replace("\n", " "));
        click(target);
        pause(3000);
    }

    @When("I open the cart from the header")
    public void openCart() {
        click(By.xpath("//span[@class='qgsuI']//*[name()='svg']"));
        new WebDriverWait(d(), Duration.ofSeconds(20)).until(dr ->
                body().toLowerCase(Locale.ROOT).contains("giia"));
        pause(1500);
    }

    @Then("the cart should show the selected product details")
    public void verifyCart() {
        String text = body();
        String low = text.toLowerCase(Locale.ROOT);

        System.out.println("===== CART PAGE =====");
        System.out.println("URL: " + d().getCurrentUrl());
        for (String line : text.split("\\r?\\n")) {
            if (!line.trim().isEmpty()) {
                System.out.println(safe(line.trim()));
            }
        }
        System.out.println("===== END CART PAGE =====");

        Assert.assertTrue(low.contains(NAME.toLowerCase(Locale.ROOT)) || low.contains("giia-mn"),
                "Product name not found in cart");
        Assert.assertTrue(Pattern.compile("(?is)size\\D{0,15}" + size + "\\b").matcher(text).find(),
                "Size " + size + " not shown in cart");
        Assert.assertTrue(low.contains("452010"), "Delivery pincode 452010 not shown in cart");

        List<Double> cartPrices = rupeeValues(text);
        Assert.assertFalse(cartPrices.isEmpty(), "No prices on cart page");
        boolean priceMatch = pdpPrices.isEmpty();
        for (Double p : pdpPrices) {
            if (cartPrices.contains(p)) {
                priceMatch = true;
                break;
            }
        }
        Assert.assertTrue(priceMatch,
                "No product page price " + pdpPrices + " found in cart prices " + cartPrices);
    }

    @Then("I print the cart total amount")
    public void printTotal() {
        String txt = body();
        Double mrp = findAmount(txt, "(?m)^Total MRP\\s*" + RUPEE + "\\s*([\\d,]+)");
        Double disc = findAmount(txt, "(?m)^Discount\\s*-\\s*" + RUPEE + "\\s*([\\d,]+)");
        Double sub = findAmount(txt, "(?m)^Subtotal\\s*" + RUPEE + "\\s*([\\d,]+)");
        Double tot = findAmount(txt, "(?m)^Total\\s*" + RUPEE + "\\s*([\\d,]+)");

        System.out.println("===== CART TOTAL =====");
        System.out.println("Total MRP : " + (mrp == null ? "not found" : String.format("Rs. %,.2f", mrp)));
        System.out.println("Discount  : " + (disc == null ? "not found" : String.format("Rs. %,.2f", disc)));
        System.out.println("Subtotal  : " + (sub == null ? "not found" : String.format("Rs. %,.2f", sub)));
        System.out.println("Total amount: " + (tot == null ? "not found" : String.format("Rs. %,.2f", tot)));
        System.out.println("===== END CART TOTAL =====");

        Assert.assertNotNull(tot, "Total amount not found on the cart page");
        Assert.assertTrue(tot > 0, "Cart total is not positive: " + tot);
        if (mrp != null && disc != null && sub != null) {
            Assert.assertEquals(mrp - disc, sub, 0.01, "MRP minus discount should equal subtotal");
        }
        Assert.assertTrue(pdpPrices.isEmpty() || pdpPrices.contains(tot),
                "Cart total " + tot + " not among product page prices " + pdpPrices);
    }
}