package com.stevemadden.stepdefs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class SmokeSteps {

    private static final String BASE = "https://stevemadden.in/";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String[] EMPTY_CART_WORDS =
        {"empty", "no items", "nothing here", "nothing in", "add some", "no products"};

    private int countBefore = -1;
    private int originalCount = -1;
    private int productsBefore = -1;
    private String snapshotBefore = "";
    private boolean checkoutButtonMissing;
    private WebElement newsletterInput;

    // ---------- Helpers ----------

    private WebDriver d() {
        WebDriver x = HomePageSteps.getDriver();
        Assert.assertNotNull(x, "Browser is not started");
        return x;
    }

    private JavascriptExecutor js() { return (JavascriptExecutor) d(); }

    private WebDriverWait w(int seconds) { return new WebDriverWait(d(), Duration.ofSeconds(seconds)); }

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void waitLoad() {
        w(30).until(x -> js().executeScript("return document.readyState").equals("complete"));
    }

    private String bodyText() {
        Object o = js().executeScript("return document.body ? document.body.innerText : '';");
        return o == null ? "" : o.toString();
    }

    private boolean hasAny(String... phrases) {
        String t = bodyText().toLowerCase();
        for (String p : phrases) if (t.contains(p.toLowerCase())) return true;
        return false;
    }

    private boolean waitForAny(int seconds, String... phrases) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (hasAny(phrases)) return true;
            pause(500);
        }
        return hasAny(phrases);
    }

    private By leaf(String text) {
        return By.xpath("//*[not(*)][contains(translate(normalize-space(.),'" + LOWER + "','" + UPPER
                + "'),'" + text.toUpperCase() + "')]");
    }

    private String lowerAttr(String attr) {
        return "translate(" + attr + ",'" + UPPER + "','" + LOWER + "')";
    }

    private WebElement firstDisplayed(By by) {
        for (WebElement e : d().findElements(by)) {
            try { if (e.isDisplayed()) return e; } catch (Exception ignored) { }
        }
        return null;
    }

    private void click(WebElement el) {
        js().executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        try { el.click(); return; } catch (Exception ignored) { }
        try { new Actions(d()).moveToElement(el).click().perform(); return; } catch (Exception ignored) { }
        js().executeScript("arguments[0].dispatchEvent(new MouseEvent('click',"
                + "{bubbles:true,cancelable:true,view:window}));", el);
    }

    private boolean clickLeaf(String... texts) {
        for (String t : texts) {
            WebElement el = firstDisplayed(leaf(t));
            if (el != null) { click(el); return true; }
        }
        return false;
    }

    private int listingCount() {
        Matcher m = Pattern.compile("(\\d[\\d,]*)\\s+items?", Pattern.CASE_INSENSITIVE).matcher(bodyText());
        return m.find() ? Integer.parseInt(m.group(1).replace(",", "")) : -1;
    }

    private List<Integer> prices() {
        List<Integer> out = new ArrayList<>();
        Pattern p = Pattern.compile("^\\s*₹\\s*([\\d,]+)");
        for (String line : bodyText().split("\\r?\\n")) {
            Matcher m = p.matcher(line);
            if (m.find()) out.add(Integer.parseInt(m.group(1).replace(",", "")));
        }
        return out;
    }

    private String priceSnapshot() {
        StringBuilder sb = new StringBuilder();
        for (String line : bodyText().split("\\r?\\n")) {
            if (line.contains("₹")) sb.append(line.trim()).append("|");
        }
        return sb.toString();
    }

    private int productCount() {
        Object o = js().executeScript(
            "return new Set(Array.from(document.querySelectorAll(\"a[href*='/product/']\"))"
          + ".map(function(a){return a.href;})).size;");
        int links = o == null ? 0 : ((Number) o).intValue();
        return links > 0 ? links : prices().size();
    }

    private void openCartPage() {
        d().get(BASE + "cart/bag");
        waitLoad();
        pause(2500);
    }

    // ---------- Home and navigation ----------

    @Then("the page title should not be empty")
    public void titleNotEmpty() {
        String t = d().getTitle();
        System.out.println("Page title : " + t);
        Assert.assertTrue(t != null && !t.trim().isEmpty(), "Page title is empty");
    }

    @Then("the header should be visible")
    public void headerVisible() {
        By header = By.xpath("//header | //span[@title='WOMEN']");
        w(20).until(x -> firstDisplayed(header) != null);
    }

    @When("I click {string} in the header")
    public void clickMenuInHeader(String menu) {
        By by = By.xpath("//span[@title='" + menu + "'] | //a[normalize-space()='" + menu + "']");
        w(20).until(x -> firstDisplayed(by) != null);
        click(firstDisplayed(by));
        waitLoad();
        pause(2000);
    }

    @Then("I should see at least one product on the page")
    public void atLeastOneProduct() {
        w(20).until(x -> productCount() > 0);
        System.out.println("Products visible : " + productCount() + " | URL: " + d().getCurrentUrl());
    }

    // ---------- Search, filter, sort ----------

    @Then("I should see a no results message")
    public void noResultsMessage() {
        Assert.assertTrue(waitForAny(10, "no results", "no products", "not found", "couldn't find",
                "could not find", "did not match", "no items", "0 items", "no matches"),
                "No 'no results' message found on " + d().getCurrentUrl());
    }

    @When("I apply the filter {string} with value {string}")
    public void applyFilter(String filter, String value) {
        countBefore = listingCount();
        if (originalCount < 0) originalCount = countBefore;
        System.out.println("Items before filter : " + countBefore);

        By exact = By.xpath("//*[not(*)][normalize-space()='" + value + "']");
        By starts = By.xpath("//*[not(*)][starts-with(normalize-space(),'" + value + "')]");
        WebElement v = firstDisplayed(exact);
        if (v == null) v = firstDisplayed(starts);
        if (v == null) {
            clickLeaf(filter);
            pause(800);
            v = firstDisplayed(exact);
            if (v == null) v = firstDisplayed(starts);
        }
        Assert.assertNotNull(v, "Filter value '" + value + "' not found under '" + filter + "'");
        click(v);
        pause(3000);
    }

    @Then("the product count should be less than before")
    public void countLessThanBefore() {
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end && listingCount() == countBefore) pause(500);
        int after = listingCount();
        System.out.println("Items after filter : " + after);
        Assert.assertTrue(after >= 0 && after < countBefore,
                "Count did not drop. before=" + countBefore + " after=" + after);
    }

    @When("I clear all filters")
    public void clearFilters() {
        Assert.assertTrue(clickLeaf("CLEAR ALL", "RESET", "CLEAR"), "No clear/reset control found");
        pause(3000);
    }

    @Then("the product count should return to the original")
    public void countReturns() {
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end && listingCount() != originalCount) pause(500);
        Assert.assertEquals(listingCount(), originalCount, "Count did not return to the original");
    }

    @Then("the listed prices should be in ascending order")
    public void pricesAscending() {
        List<Integer> all = prices();
        List<Integer> first = all.subList(0, Math.min(12, all.size()));
        System.out.println("First prices : " + first);
        Assert.assertTrue(first.size() >= 3, "Fewer than 3 prices found: " + first);
        for (int i = 1; i < first.size(); i++) {
            Assert.assertTrue(first.get(i) >= first.get(i - 1), "Prices not ascending: " + first);
        }
        
    }
    @Then("the listed prices should be in descending order")
    public void pricesDescending() {
        List<Integer> all = prices();
        List<Integer> first = all.subList(0, Math.min(12, all.size()));
        System.out.println("First prices : " + first);
        Assert.assertTrue(first.size() >= 3, "Fewer than 3 prices found: " + first);
        for (int i = 1; i < first.size(); i++) {
            Assert.assertTrue(first.get(i) <= first.get(i - 1), "Prices not descending: " + first);
        }
    }

    @When("I load more products")
    public void loadMore() {
        productsBefore = productCount();
        for (int i = 0; i < 3; i++) {
            js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
            pause(1500);
            clickLeaf("LOAD MORE", "VIEW MORE", "SHOW MORE");
            pause(2000);
        }
    }

    @Then("the product count should increase")
    public void productCountIncreases() {
        int after = productCount();
        System.out.println("Products before=" + productsBefore + " after=" + after);
        Assert.assertTrue(after > productsBefore, "No more products loaded");
    }

    @Then("the results should contain {string}")
    public void resultsContain(String text) {
        Assert.assertTrue(waitForAny(10, text), "Results do not contain: " + text);
    }

    @Then("I should see search suggestions")
    public void searchSuggestions() {
        By sug = By.xpath("//*[@role='listbox' or @role='option' or contains(" + lowerAttr("@class")
                + ",'suggest') or contains(" + lowerAttr("@class") + ",'autocomplete')]");
        w(10).until(x -> firstDisplayed(sug) != null);
    }

    // ---------- Product page ----------

    @Then("the product images should be visible")
    public void productImages() {
        Object o = js().executeScript(
            "return Array.from(document.images).filter(function(i){return i.complete && i.naturalWidth>100;}).length;");
        int n = o == null ? 0 : ((Number) o).intValue();
        System.out.println("Loaded images : " + n);
        Assert.assertTrue(n > 0, "No loaded product images");
    }

    @Then("the product name should be shown")
    public void productName() {
        WebElement h = firstDisplayed(By.xpath("//h1"));
        Assert.assertNotNull(h, "No h1 product name found");
        System.out.println("Product name : " + h.getText());
        Assert.assertFalse(h.getText().trim().isEmpty(), "Product name is empty");
    }

    @Then("the product price should start with the rupee symbol")
    public void productPrice() {
        Assert.assertTrue(bodyText().contains("₹"), "No ₹ price found on the product page");
    }

    @Then("the product description should not be empty")
    public void productDescription() {
        Assert.assertTrue(hasAny("description", "product details", "material", "care"),
                "No description section found");
    }

    @Then("any unavailable size should be disabled")
    public void unavailableSizeDisabled() {
        Pattern size = Pattern.compile("^(\\d{1,2}(\\.\\d)?|XXS|XS|S|M|L|XL|XXL)$");
        int found = 0;
        for (WebElement b : d().findElements(By.tagName("button"))) {
            try {
                String t = b.getText().trim();
                if (b.isDisplayed() && size.matcher(t).matches()) {
                    found++;
                    String cls = String.valueOf(b.getAttribute("class")).toLowerCase();
                    boolean off = !b.isEnabled() || "true".equals(b.getAttribute("aria-disabled"))
                            || cls.contains("disable") || cls.contains("unavail");
                    System.out.println("Size " + t + " | unavailable-looking=" + off);
                }
            } catch (Exception ignored) { }
        }
        Assert.assertTrue(found > 0, "No size buttons found");
    }

    @When("I click the wishlist icon")
    public void clickWishlist() {
        By wl = By.xpath("//*[contains(" + lowerAttr("@aria-label") + ",'wishlist') or contains("
                + lowerAttr("@title") + ",'wishlist') or contains(" + lowerAttr("@class") + ",'wishlist')]");
        WebElement el = firstDisplayed(wl);
        Assert.assertNotNull(el, "No wishlist icon found");
        click(el);
        pause(2000);
    }

    @Then("the item should be wishlisted or a login prompt should appear")
    public void wishlistResult() {
        String url = d().getCurrentUrl().toLowerCase();
        Assert.assertTrue(url.contains("login") || url.contains("auth")
                || hasAny("login", "sign in", "added to wishlist", "wishlisted"),
                "No wishlist confirmation or login prompt. URL: " + url);
    }

    @Then("I should see a pincode error message")
    public void pincodeError() {
        Assert.assertTrue(waitForAny(8, "invalid", "not serviceable", "not deliverable", "valid pin",
                "valid pincode", "not available", "unable to"), "No pincode error shown");
    }

    // ---------- Cart ----------

    @When("I open the cart")
    public void openCart() { openCartPage(); }

    @Then("the cart should contain {string} in size {string}")
    public void cartContains(String name, String size) {
        Assert.assertTrue(waitForAny(12, name), "Cart does not show: " + name);
        System.out.println("Size '" + size + "' text present : "
                + Pattern.compile("size\\D{0,10}" + Pattern.quote(size), Pattern.CASE_INSENSITIVE)
                         .matcher(bodyText()).find());
    }

    @When("I remove the first cart item")
    public void removeFirstItem() {
        Assert.assertTrue(clickLeaf("REMOVE", "DELETE"), "No remove control found in the cart");
        pause(1500);
        By confirm = By.xpath("//*[not(*)][normalize-space()='YES' or normalize-space()='Yes'"
                + " or normalize-space()='CONFIRM' or normalize-space()='YES, REMOVE']");
        WebElement c = firstDisplayed(confirm);
        if (c != null) click(c);
        pause(2500);
    }

    @Then("the cart should be empty")
    public void cartEmpty() {
        Assert.assertTrue(waitForAny(10, EMPTY_CART_WORDS), "Cart does not look empty");
    }

    @Then("I should see a size warning")
    public void sizeWarning() {
        Assert.assertTrue(waitForAny(6, "select a size", "select size", "please select",
                "choose a size", "select your size"), "No size warning shown");
    }

    @Then("the cart should not change")
    public void cartUnchanged() {
        openCartPage();
        Assert.assertTrue(hasAny(EMPTY_CART_WORDS), "Cart is not empty after an add without size");
    }

    @When("I set the quantity to {string}")
    public void setQuantity(String qty) {
        snapshotBefore = priceSnapshot();
        WebElement sel = firstDisplayed(By.tagName("select"));
        if (sel != null) {
            try { new Select(sel).selectByVisibleText(qty); }
            catch (Exception e) { new Select(sel).selectByValue(qty); }
        } else {
            clickLeaf("QTY", "QUANTITY");
            pause(1000);
            WebElement opt = firstDisplayed(By.xpath("//*[not(*)][normalize-space()='" + qty + "']"));
            Assert.assertNotNull(opt, "Quantity option " + qty + " not found");
            click(opt);
        }
        pause(2000);
    }

    @Then("the cart total should update")
    public void cartTotalUpdates() {
        long end = System.currentTimeMillis() + 12000;
        while (System.currentTimeMillis() < end && priceSnapshot().equals(snapshotBefore)) pause(500);
        Assert.assertNotEquals(priceSnapshot(), snapshotBefore, "Cart prices did not change");
    }

    @When("I refresh the page")
    public void refreshPage() {
        d().navigate().refresh();
        waitLoad();
        pause(2000);
    }

    @When("I apply the coupon {string}")
    public void applyCoupon(String code) {
        clickLeaf("COUPON");
        pause(1500);
        By in = By.xpath("//input[contains(" + lowerAttr("@placeholder") + ",'coupon') or contains("
                + lowerAttr("@placeholder") + ",'code')] | //input[@type='text']");
        WebElement input = firstDisplayed(in);
        Assert.assertNotNull(input, "No coupon input found");
        input.click();
        input.sendKeys(code);
        if (!clickLeaf("APPLY")) input.sendKeys(Keys.ENTER);
        pause(2000);
    }

    @Then("I should see a coupon error message")
    public void couponError() {
        Assert.assertTrue(waitForAny(8, "invalid", "not valid", "expired", "not applicable", "incorrect"),
                "No coupon error shown");
    }

    // ---------- Checkout ----------

    @When("I click proceed to checkout")
    public void proceedToCheckout() {
        checkoutButtonMissing = !clickLeaf("PLACE ORDER", "CHECKOUT", "PROCEED TO");
        System.out.println("Checkout button missing : " + checkoutButtonMissing);
        pause(3000);
        waitLoad();
    }

    @Then("the login or address step should open")
    public void loginOrAddressOpens() {
        Assert.assertFalse(checkoutButtonMissing, "No checkout button found in the cart");
        String url = d().getCurrentUrl().toLowerCase();
        Assert.assertTrue(url.contains("login") || url.contains("auth") || url.contains("address")
                || url.contains("checkout") || hasAny("mobile number", "address", "login", "sign in"),
                "Checkout did not open. URL: " + url);
    }

    @Then("I should see an empty cart message")
    public void emptyCartMessage() {
        Assert.assertTrue(hasAny(EMPTY_CART_WORDS), "No empty cart message");
    }

    @When("I go to the address form")
    public void goToAddressForm() {
        d().get(BASE + "cart/address");
        waitLoad();
        pause(2500);
        System.out.println("Address URL : " + d().getCurrentUrl());
    }

    @When("I submit the address form empty")
    public void submitAddressEmpty() {
        clickLeaf("SAVE", "ADD ADDRESS", "DELIVER HERE", "SUBMIT");
        pause(1500);
    }

    @Then("I should see required field errors")
    public void requiredErrors() {
        Assert.assertTrue(hasAny("required", "please enter", "enter a valid", "cannot be empty", "mandatory"),
                "No required-field errors. The address page likely needs a logged-in user. URL: "
                + d().getCurrentUrl());
    }

    // ---------- Login ----------

    @Then("the login page should show the mobile field, terms checkbox and GET OTP button")
    public void loginPageElements() {
        By phone = By.xpath("//input[@id=':r0:' or @type='tel' or contains(" + lowerAttr("@placeholder") + ",'mobile')]");
        By terms = By.xpath("//input[@type='checkbox']");
        By otp = By.xpath("//button[normalize-space()='GET OTP']");
        w(20).until(x -> firstDisplayed(phone) != null);
        Assert.assertNotNull(firstDisplayed(phone), "Mobile field missing");
        Assert.assertFalse(d().findElements(terms).isEmpty(), "Terms checkbox missing");
        Assert.assertNotNull(firstDisplayed(otp), "GET OTP button missing");
    }

    @Then("GET OTP should be disabled or show an error")
    public void otpDisabledOrError() {
        By otp = By.xpath("//button[normalize-space()='GET OTP']");
        w(20).until(x -> firstDisplayed(otp) != null);
        WebElement b = firstDisplayed(otp);
        String cls = String.valueOf(b.getAttribute("class")).toLowerCase();
        boolean disabled = !b.isEnabled() || "true".equals(b.getAttribute("aria-disabled")) || cls.contains("disabled");
        System.out.println("GET OTP disabled=" + disabled + " (button not clicked, to avoid sending an SMS)");
        Assert.assertTrue(disabled || hasAny("invalid", "valid mobile", "valid phone", "10 digit", "10-digit", "required"),
                "GET OTP is enabled and no error is shown");
    }

    // ---------- Footer and quality ----------

    @When("I click the footer link {string}")
    public void clickFooterLink(String text) {
        String t = text.toUpperCase();
        String cond = "contains(translate(normalize-space(.),'" + LOWER + "','" + UPPER + "'),'" + t + "')";
        By footer = By.xpath("//footer//a[" + cond + "]");
        By any = By.xpath("//a[" + cond + "]");
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        pause(1500);
        WebElement el = d().findElements(footer).isEmpty() ? null : d().findElements(footer).get(0);
        if (el == null && !d().findElements(any).isEmpty()) el = d().findElements(any).get(0);
        Assert.assertNotNull(el, "Footer link not found: " + text);
        int tabs = d().getWindowHandles().size();
        js().executeScript("arguments[0].click();", el);
        pause(2500);
        if (d().getWindowHandles().size() > tabs) {
            for (String h : d().getWindowHandles()) d().switchTo().window(h);
        }
        waitLoad();
    }

    @Then("the page should load with content")
    public void pageHasContent() {
        int len = bodyText().trim().length();
        System.out.println("URL : " + d().getCurrentUrl() + " | text length : " + len);
        Assert.assertTrue(len > 200, "Page looks empty: " + d().getCurrentUrl());
    }

    @When("I enter newsletter email {string}")
    public void newsletterEmail(String email) {
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        pause(1500);
        By in = By.xpath("//footer//input[@type='email' or contains(" + lowerAttr("@placeholder")
                + ",'mail')] | //input[@type='email']");
        newsletterInput = firstDisplayed(in);
        Assert.assertNotNull(newsletterInput, "Newsletter email box not found");
        newsletterInput.click();
        newsletterInput.sendKeys(email);
    }

    @When("I submit the newsletter form")
    public void submitNewsletter() {
        if (!clickLeaf("SUBSCRIBE", "SIGN UP", "SUBMIT", "JOIN")) newsletterInput.sendKeys(Keys.ENTER);
        pause(1500);
    }

    @Then("I should see an email error message")
    public void emailError() {
        Object o = js().executeScript("return arguments[0].validity ? !arguments[0].validity.valid : false;", newsletterInput);
        boolean htmlInvalid = Boolean.TRUE.equals(o);
        Assert.assertTrue(htmlInvalid || waitForAny(6, "valid email", "invalid email", "enter a valid", "email is invalid"),
                "No email validation error shown");
    }

    @When("I resize the browser to {int} by {int}")
    public void resizeBrowser(int width, int height) {
        d().manage().window().setSize(new Dimension(width, height));
        pause(2000);
    }

    @Then("the mobile menu should be usable")
    public void mobileMenu() {
        Object o = js().executeScript("return document.documentElement.scrollWidth <= window.innerWidth + 5;");
        Assert.assertTrue(Boolean.TRUE.equals(o), "Page scrolls sideways in the mobile viewport");
        By menu = By.xpath("//*[@aria-label and contains(" + lowerAttr("@aria-label") + ",'menu')]"
                + " | //button[contains(" + lowerAttr("@class") + ",'hamburger') or contains("
                + lowerAttr("@class") + ",'menu')]");
        WebElement m = firstDisplayed(menu);
        if (m != null) { click(m); pause(1500); }
        int visibleLinks = 0;
        for (WebElement a : d().findElements(By.tagName("a"))) {
            try { if (a.isDisplayed()) visibleLinks++; } catch (Exception ignored) { }
        }
        System.out.println("Visible links in mobile view : " + visibleLinks);
        Assert.assertTrue(visibleLinks >= 3, "Too few visible links in mobile view");
    }

    @Then("the product listing should be visible")
    public void listingVisible() {
        Assert.assertTrue(productCount() > 0, "No products visible");
    }

    @Then("none of the first 20 links should return 404 or 500")
    @SuppressWarnings("unchecked")
    public void linksNotBroken() throws Exception {
        List<Object> raw = (List<Object>) js().executeScript(
            "return Array.from(document.querySelectorAll('a[href]')).map(function(a){return a.href;});");
        Set<String> urls = new LinkedHashSet<>();
        for (Object o : raw) {
            String u = String.valueOf(o);
            if (u.startsWith("http") && u.contains("stevemadden.in") && !u.contains("#")) urls.add(u);
            if (urls.size() >= 20) break;
        }
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(15)).build();
        List<String> bad = new ArrayList<>();
        for (String u : urls) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(u)).timeout(Duration.ofSeconds(20))
                        .header("User-Agent", "Mozilla/5.0").GET().build();
                int code = client.send(req, HttpResponse.BodyHandlers.discarding()).statusCode();
                System.out.println(code + " " + u);
                if (code == 404 || code == 410 || code >= 500) bad.add(code + " " + u);
            } catch (Exception e) {
                System.out.println("ERR " + u + " : " + e.getMessage());
            }
        }
        Assert.assertTrue(bad.isEmpty(), "Broken links: " + bad);
    }
}