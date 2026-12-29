package com.stevemadden.stepdefs;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class Ui {

    public static final String RUPEE = "\u20B9";
    private static final Pattern MONEY = Pattern.compile("\u20B9\\s*([\\d,]+(?:\\.\\d+)?)");
    private static final By PRODUCT_LINK = By.cssSelector("a[href*='/product/']");

    private static WebDriver driver;

    private Ui() {
    }

    public static class Card {
        public String title = "";
        public String href = "";
        public double sell;
        public double mrp;
        public int pct;

        @Override
        public String toString() {
            return title + " | sell=" + sell + " mrp=" + mrp + " pct=" + pct + " | " + href;
        }
    }

    // Replace this method body if your project already has a driver holder.
    public static WebDriver d() {
        if (driver == null) {
            ChromeOptions o = new ChromeOptions();
            if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
                o.addArguments("--headless=new");
            }
            o.addArguments("--window-size=1920,1080", "--disable-notifications", "--remote-allow-origins=*");
            driver = new ChromeDriver(o);
        }
        return driver;
    }

    public static void quit() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    public static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void ready() {
        new WebDriverWait(d(), Duration.ofSeconds(30)).until(x ->
                "complete".equals(((JavascriptExecutor) x).executeScript("return document.readyState")));
    }

    public static void open(String url) {
        d().get(url);
        ready();
        pause(2500);
    }

    public static String body() {
        return d().findElement(By.tagName("body")).getText();
    }

    public static String safe(String s) {
        return s == null ? "" : s.replace(RUPEE, "Rs ");
    }

    public static void click(By by) {
        RuntimeException last = null;
        for (int i = 0; i < 3; i++) {
            try {
                WebElement e = new WebDriverWait(d(), Duration.ofSeconds(20))
                        .until(ExpectedConditions.presenceOfElementLocated(by));
                jsClick(e);
                return;
            } catch (StaleElementReferenceException ex) {
                last = ex;
                pause(500);
            }
        }
        throw last;
    }

    private static void jsClick(WebElement e) {
        JavascriptExecutor js = (JavascriptExecutor) d();
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", e);
        pause(300);
        try {
            e.click();
        } catch (Exception ex) {
            js.executeScript("arguments[0].click();", e);
        }
    }

    public static List<Double> rupees(String text) {
        List<Double> out = new ArrayList<>();
        Matcher m = MONEY.matcher(text);
        while (m.find()) {
            out.add(Double.parseDouble(m.group(1).replace(",", "")));
        }
        return out;
    }

    public static Double amount(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        if (m.find()) {
            return Double.parseDouble(m.group(1).replace(",", ""));
        }
        return null;
    }

    public static int itemCount() {
        Matcher m = Pattern.compile("(\\d[\\d,]*)\\s*(items|products|results)", Pattern.CASE_INSENSITIVE)
                .matcher(body());
        return m.find() ? Integer.parseInt(m.group(1).replace(",", "")) : -1;
    }

    public static int productCount() {
        int n = itemCount();
        return n > 0 ? n : cards().size();
    }

    public static List<Card> cards() {
        Map<String, Card> map = new LinkedHashMap<>();
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                map.clear();
                for (WebElement a : d().findElements(PRODUCT_LINK)) {
                    String href = a.getAttribute("href");
                    if (href == null || map.containsKey(href)) {
                        continue;
                    }
                    String text = a.getText();
                    WebElement cur = a;
                    for (int up = 0; up < 4 && !text.contains(RUPEE); up++) {
                        WebElement parent = cur.findElement(By.xpath("./.."));
                        if (parent.findElements(PRODUCT_LINK).size() > 1) {
                            break;
                        }
                        cur = parent;
                        text = cur.getText();
                    }
                    List<Double> p = rupees(text);
                    if (p.isEmpty()) {
                        continue;
                    }
                    Card c = new Card();
                    c.href = href;
                    c.sell = p.stream().min(Double::compare).get();
                    c.mrp = p.stream().max(Double::compare).get();
                    Matcher pm = Pattern.compile("(\\d{1,2})\\s*%").matcher(text);
                    c.pct = pm.find() ? Integer.parseInt(pm.group(1)) : 0;
                    for (String line : text.split("\\R")) {
                        String t = line.trim();
                        if (!t.isEmpty() && !t.contains(RUPEE) && !t.contains("%")) {
                            c.title = t;
                            break;
                        }
                    }
                    map.put(href, c);
                }
                return new ArrayList<>(map.values());
            } catch (StaleElementReferenceException ex) {
                pause(500);
            }
        }
        return new ArrayList<>(map.values());
    }

    public static List<Card> cardsWait(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        List<Card> c = cards();
        while (c.isEmpty() && System.currentTimeMillis() < end) {
            ((JavascriptExecutor) d()).executeScript("window.scrollBy(0,600)");
            pause(1000);
            c = cards();
        }
        return c;
    }

    public static void waitForBag() {
        try {
            new WebDriverWait(d(), Duration.ofSeconds(15)).until(x ->
                    body().contains(RUPEE) || body().toLowerCase(Locale.ROOT).contains("no items"));
        } catch (RuntimeException ignored) {
            // continue; the assertion will report what is on the page
        }
    }

    public static String pickFirstSize() {
        By sizes = By.xpath("//*[self::div or self::span or self::button or self::li]"
                + "[not(*)][string-length(normalize-space(.))<=4]");
        for (WebElement e : d().findElements(sizes)) {
            try {
                String t = e.getText().trim();
                if (!t.matches("\\d{1,2}(\\.5)?")) {
                    continue;
                }
                double v = Double.parseDouble(t);
                String cls = String.valueOf(e.getAttribute("class")).toLowerCase(Locale.ROOT);
                if (v < 3 || v > 13 || !e.isDisplayed() || cls.contains("disab") || cls.contains("soldout")
                        || "true".equals(e.getAttribute("aria-disabled"))) {
                    continue;
                }
                jsClick(e);
                pause(800);
                return t;
            } catch (StaleElementReferenceException ex) {
                // skip and continue with next candidate
            }
        }
        return null;
    }

    public static void addToCart() {
        click(By.xpath("//div[@class='IofJ5']//button[@type='button'] | //button[contains(translate("
                + "normalize-space(.),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'ADD TO')]"));
        pause(2500);
    }

    public static void openBag() {
        try {
            click(By.xpath("//span[@class='qgsuI']//*[name()='svg']"));
        } catch (Exception e) {
            d().get("https://stevemadden.in/cart/bag");
        }
        ready();
        waitForBag();
        pause(1500);
    }
}