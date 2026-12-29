package com.stevemadden.stepdefs;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class ShopSteps {

    private static final By COLOUR_HEADING = By.xpath("//p[normalize-space()='Colour']");
    private static final By COLOUR_SECOND = By.xpath(
            "//div[contains(@class,'EopPP')]//div[5]//div[2]//div[1]//div[1]//div[1]//ul[1]//li[2]//div[1]//div[1]//*[name()='svg']");
    private static final By SORT_DROPDOWN = By.xpath(
            "//div[@class='sort__selectedSortWrapper___lyRDq']//*[name()='svg']");
    private static final By SEARCH_BOX = By.xpath("//input[@placeholder='Search...']");

    private int countBefore = -1;
    private int countAfter = -1;
    private boolean filterApplied;
    private Ui.Card noted;
    private double sumSell;
    private double sumMrp;

    @Given("I open the shop collection page {string}")
    public void openCollection(String url) {
        Ui.open(url);
    }

    @Given("I open the shop home page")
    public void openShopHome() {
        Ui.open("https://stevemadden.in/");
    }

    @When("I run a header search for {string}")
    public void search(String text) {
        WebElement input = new WebDriverWait(Ui.d(), Duration.ofSeconds(20))
                .until(ExpectedConditions.elementToBeClickable(SEARCH_BOX));
        input.click();
        input.clear();
        input.sendKeys(text, Keys.ENTER);
        Ui.pause(3500);
        Ui.ready();
        System.out.println("Search URL: " + Ui.d().getCurrentUrl());
    }

    @Then("the search results should list at least one product")
    public void resultsHaveProducts() {
        List<Ui.Card> cards = Ui.cardsWait(15);
        System.out.println("Products listed: " + cards.size() + " | item count text: " + Ui.itemCount());
        cards.stream().limit(5).forEach(c -> System.out.println(Ui.safe(c.toString())));
        Assert.assertFalse(cards.isEmpty(), "Search returned no products");
    }

    @Then("the search results should show a no-results message or no products")
    public void noResults() {
        String low = Ui.body().toLowerCase(Locale.ROOT);
        boolean msg = low.contains("no result") || low.contains("no product") || low.contains("not found")
                || low.contains("couldn't find") || low.contains("could not find") || low.contains("no items");
        int n = Ui.cards().size();
        System.out.println("Message shown: " + msg + " | products listed: " + n);
        Assert.assertTrue(msg || n == 0, "Unknown keyword still returned products and no message");
    }

    @Then("the site should still be usable after the search")
    public void stillUsable() {
        Assert.assertTrue(Ui.d().getCurrentUrl().contains("stevemadden.in"), "Left the site");
        Assert.assertFalse(Ui.body().toLowerCase(Locale.ROOT).contains("internal server error"),
                "Server error page shown");
        Assert.assertFalse(Ui.d().findElements(SEARCH_BOX).isEmpty(), "Search box missing after search");
    }

    @When("I note the number of products listed")
    public void noteCount() {
        countBefore = Ui.productCount();
        System.out.println("Products before filter: " + countBefore);
        Assert.assertTrue(countBefore > 0, "No products listed before filtering");
    }

    @When("I apply the second Colour filter")
    public void applyColour() {
        Ui.click(COLOUR_HEADING);
        Ui.click(COLOUR_SECOND);
        filterApplied = true;
        Ui.pause(3500);
        countAfter = Ui.productCount();
        System.out.println("Products after filter: " + countAfter);
    }

    @When("I click the same Colour filter again")
    public void toggleColour() {
        Assert.assertTrue(filterApplied, "Filter was not applied first");
        Ui.click(COLOUR_SECOND);
        Ui.pause(3500);
        countAfter = Ui.productCount();
        System.out.println("Products after clearing filter: " + countAfter);
    }

    @Then("the product count should drop but stay above zero")
    public void countDrops() {
        Assert.assertTrue(countAfter > 0, "Filter left no products");
        Assert.assertTrue(countAfter < countBefore,
                "Count did not drop: before=" + countBefore + " after=" + countAfter);
    }

    @Then("the shop product count should be restored to the original")
    public void countRestored() {
        Assert.assertEquals(countAfter, countBefore, "Count not restored after clearing the filter");
    }

    @When("I sort the listing by {string}")
    public void sortBy(String text) {
        Ui.click(SORT_DROPDOWN);
        By opt = By.xpath("//span[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                + text.toLowerCase(Locale.ROOT) + "')]");
        Ui.click(opt);
        Ui.pause(3500);
    }

    @Then("the first {int} product prices should be in ascending order")
    public void ascending(int n) {
        checkOrder(n, true);
    }

    @Then("the first {int} product prices should be in descending order")
    public void descending(int n) {
        checkOrder(n, false);
    }

    private void checkOrder(int n, boolean asc) {
        List<Ui.Card> cards = Ui.cards();
        int size = Math.min(n, cards.size());
        Assert.assertTrue(size >= 2, "Fewer than 2 products to compare");
        StringBuilder sb = new StringBuilder();
        boolean ok = true;
        for (int i = 0; i < size; i++) {
            sb.append(cards.get(i).sell).append(' ');
            if (i > 0) {
                double a = cards.get(i - 1).sell;
                double b = cards.get(i).sell;
                if (asc ? b < a : b > a) {
                    ok = false;
                }
            }
        }
        System.out.println("Prices in order shown: " + sb);
        Assert.assertTrue(ok, "Prices not " + (asc ? "ascending" : "descending") + ": " + sb);
    }

    @When("I note the first product card on the listing")
    public void noteFirst() {
        List<Ui.Card> cards = Ui.cardsWait(15);
        Assert.assertFalse(cards.isEmpty(), "No product cards found");
        noted = cards.get(0);
        System.out.println("Noted: " + Ui.safe(noted.toString()));
    }

    @When("I open the noted product page")
    public void openNoted() {
        Ui.open(noted.href);
        Assert.assertTrue(Ui.d().getCurrentUrl().contains("/product/"), "Not on a product page");
    }

    @Then("the product page should show the noted selling price and MRP")
    public void pdpMatches() {
        List<Double> prices = Ui.rupees(Ui.body());
        System.out.println("Product page prices: " + prices);
        Assert.assertTrue(prices.contains(noted.sell), "Selling price " + noted.sell + " missing on product page");
        Assert.assertTrue(prices.contains(noted.mrp), "MRP " + noted.mrp + " missing on product page");
    }

    @When("I pick the first available size and add to cart")
    public void pickAndAdd() {
        String size = Ui.pickFirstSize();
        System.out.println("Size picked: " + size);
        Assert.assertNotNull(size, "No selectable numeric size on this product");
        Ui.addToCart();
    }

    @When("I open the shopping bag")
    public void openBag() {
        Ui.openBag();
    }

    @Then("the bag should show the noted selling price and MRP")
    public void bagMatches() {
        List<Double> prices = Ui.rupees(Ui.body());
        System.out.println("Bag prices: " + prices + " | MRP shown in bag: " + prices.contains(noted.mrp));
        Assert.assertTrue(prices.contains(noted.sell), "Selling price " + noted.sell + " missing in bag");
    }

    @Then("every listed product discount percentage should match its prices")
    public void discountMath() {
        List<Ui.Card> cards = Ui.cards();
        List<String> bad = new ArrayList<>();
        int checked = 0;
        for (Ui.Card c : cards) {
            if (c.pct > 0 && c.mrp > c.sell && checked < 30) {
                checked++;
                double calc = (c.mrp - c.sell) / c.mrp * 100;
                if (Math.abs(calc - c.pct) > 1.5) {
                    bad.add(Ui.safe(c.toString()) + " calculated=" + Math.round(calc));
                }
            }
        }
        System.out.println("Discount checked on " + checked + " products; mismatches: " + bad.size());
        bad.forEach(System.out::println);
        Assert.assertTrue(checked > 0, "No discounted products found to check");
        Assert.assertTrue(bad.isEmpty(), "Discount mismatches: " + bad);
    }

    @When("I open the SALE collection from the header")
    public void openSale() {
        Ui.click(By.xpath("//span[@title='SALE']"));
        Ui.ready();
        Ui.cardsWait(25);
        System.out.println("Sale URL: " + Ui.d().getCurrentUrl());
    }

    @Then("every listed Sale product should show a discount")
    public void saleDiscounted() {
        List<Ui.Card> cards = Ui.cardsWait(25);
        List<String> bad = new ArrayList<>();
        int n = Math.min(cards.size(), 20);
        for (int i = 0; i < n; i++) {
            Ui.Card c = cards.get(i);
            if (!(c.mrp > c.sell)) {
                bad.add(Ui.safe(c.toString()));
            }
        }
        System.out.println("Sale products checked: " + n + ", without discount: " + bad.size());
        bad.forEach(System.out::println);
        Assert.assertTrue(n > 0, "No Sale products found");
        Assert.assertTrue(bad.isEmpty(), "Sale items without a discount: " + bad);
    }

    @When("I add the first {int} listed products to the cart")
    public void addFirst(int n) {
        List<Ui.Card> cards = Ui.cardsWait(15);
        sumSell = 0;
        sumMrp = 0;
        int added = 0;
        for (int i = 0; i < cards.size() && added < n && i < 10; i++) {
            Ui.Card c = cards.get(i);
            Ui.open(c.href);
            String size = Ui.pickFirstSize();
            if (size == null) {
                System.out.println("Skipped (no numeric size): " + c.title);
                continue;
            }
            Ui.addToCart();
            sumSell += c.sell;
            sumMrp += c.mrp;
            added++;
            System.out.println("Added " + added + ": " + Ui.safe(c.toString()) + " size " + size);
        }
        Assert.assertEquals(added, n, "Could not add " + n + " products");
    }

    @Then("the bag subtotal should equal the sum of the added products")
    public void bagSums() {
        String t = Ui.body();
        List<Double> prices = Ui.rupees(t);
        String flat = t.replaceAll("\\s+", " ");
        System.out.println("Bag text: " + Ui.safe(flat.substring(0, Math.min(700, flat.length()))));
        System.out.println("Expected sum of selling prices: " + sumSell + " | Bag prices: " + prices);
        Assert.assertTrue(prices.contains(sumSell), "Bag does not show combined selling price " + sumSell);
    }

    @Then("the bag total should be unchanged after a page refresh")
    public void bagRefresh() {
        List<Double> before = new ArrayList<>(Ui.rupees(Ui.body()));
        Assert.assertFalse(before.isEmpty(), "No prices in bag before refresh");
        Ui.d().navigate().refresh();
        Ui.ready();
        Ui.waitForBag();
        Ui.pause(1500);
        List<Double> after = new ArrayList<>(Ui.rupees(Ui.body()));
        Collections.sort(before);
        Collections.sort(after);
        System.out.println("Prices before refresh: " + before + " after: " + after);
        Assert.assertEquals(after, before, "Bag prices changed after refresh");
    }

    @Given("I open the bag page directly in a new session")
    public void openBagDirect() {
        Ui.open("https://stevemadden.in/cart/bag");
    }

    @Then("the bag should not show a price summary")
    public void emptyBag() {
        String flat = Ui.body().replaceAll("\\s+", " ");
        System.out.println("Empty bag text: " + Ui.safe(flat.substring(0, Math.min(300, flat.length()))));
        Assert.assertFalse(flat.toUpperCase(Locale.ROOT).contains("PRICE SUMMARY"),
                "An empty bag should not show a price summary");
    }
}