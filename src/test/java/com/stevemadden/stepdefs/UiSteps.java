package com.stevemadden.stepdefs;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class UiSteps {
	
	private static final String BASE = "https://stevemadden.in/";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    
    private WebDriver d() {
        WebDriver x = HomePageSteps.getDriver();
        Assert.assertNotNull(x, "Browser is not started");
        return x;
    }
    
    
    private JavascriptExecutor js() { return (JavascriptExecutor) d(); }

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    
    
    private void waitLoad() {
        new WebDriverWait(d(), Duration.ofSeconds(30)).until(
            x -> js().executeScript("return document.readyState").equals("complete"));
    }

    
    private WebElement firstDisplayed(By by) {
        for (WebElement e : d().findElements(by)) {
            try { if (e.isDisplayed()) return e; } catch (Exception ignored) { }
        }
        return null;
    }
    
    
    private boolean waitDisplayed(By by, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (firstDisplayed(by) != null) return true;
            pause(500);
        }
        return firstDisplayed(by) != null;
    }
    
    private String bodyText() {
        Object o = js().executeScript("return document.body ? document.body.innerText : '';");
        return o == null ? "" : o.toString();
    }

    
    private void scrollAll() {
        long h = ((Number) js().executeScript("return document.body.scrollHeight;")).longValue();
        int guard = 0;
        for (long y = 0; y < h && guard < 80; y += 600, guard++) {
            js().executeScript("window.scrollTo(0, arguments[0]);", y);
            pause(250);
            h = ((Number) js().executeScript("return document.body.scrollHeight;")).longValue();
        }
        js().executeScript("window.scrollTo(0, 0);");
        pause(500);
    }
    
    
    @SuppressWarnings("unchecked")
    private List<Object> jsList(String script, Object... args) {
        return (List<Object>) js().executeScript(script, args);
    }
    
    @When("I open the page {string}")
    public void openPage(String path) {
        d().get(BASE + path);
        waitLoad();
        pause(2500);
    }
    
    @When("I scroll through the whole page")
    public void scrollThroughPage() {
        scrollAll();
    }

    
    @Then("the menu {string} should be visible in the header")
    public void menuVisible(String menu) {
        By by = By.xpath("//a[normalize-space()='" + menu + "'] | //span[@title='" + menu + "']");
        Assert.assertTrue(waitDisplayed(by, 15), "Menu not visible: " + menu);
    }
    
    @Then("the site logo should be visible")
    public void logoVisible() {
        By logo = By.xpath("//a[@href='" + BASE + "' or @href='/']//*[name()='img' or name()='svg']");
        Assert.assertTrue(waitDisplayed(logo, 15), "Site logo not visible");
    }

    
    @Then("the cart link should be visible")
    public void cartLinkVisible() {
        Assert.assertTrue(waitDisplayed(By.xpath("//a[contains(@href,'/cart/bag')]"), 15),
                "Cart link not visible");
    }

    
    @Then("the header or logo should be visible")
    public void headerOrLogoVisible() {
        By any = By.xpath("//header | //a[@href='" + BASE + "' or @href='/']//*[name()='img' or name()='svg']");
        Assert.assertTrue(waitDisplayed(any, 10), "Neither header nor logo is visible");
    }
    
    @Then("the footer link {string} should be visible")
    public void footerLinkVisible(String text) {
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        pause(1200);
        By by = By.xpath("//footer//a[normalize-space()='" + text + "'] | //a[normalize-space()='" + text + "']");
        Assert.assertTrue(waitDisplayed(by, 10), "Footer link not visible: " + text);
    }
    
    
    @Then("the footer should show the support email and phone number")
    public void footerContact() {
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        pause(1200);
        int mail = d().findElements(By.xpath("//a[starts-with(@href,'mailto:')]")).size();
        int tel = d().findElements(By.xpath("//a[starts-with(@href,'tel:')]")).size();
        System.out.println("mailto links : " + mail + " | tel links : " + tel);
        Assert.assertTrue(mail > 0, "No mailto link found");
        Assert.assertTrue(tel > 0, "No tel link found");
    }

    
    
    @Then("no more than {int} images should be broken")
    public void brokenImages(int allowed) {
        List<Object> bad = jsList(
            "var out=[];Array.from(document.images).forEach(function(i){"
          + "var r=i.getBoundingClientRect();var cs=getComputedStyle(i);"
          + "if(r.width>2&&r.height>2&&r.right>0&&r.left<window.innerWidth&&i.src"
          + "&&cs.visibility!=='hidden'&&cs.display!=='none'){"
          + "if(!i.complete||i.naturalWidth===0){out.push(i.currentSrc||i.src);}}});return out;");
        System.out.println("Broken images : " + bad.size());
        for (int i = 0; i < Math.min(10, bad.size()); i++) System.out.println("  " + bad.get(i));
        Assert.assertTrue(bad.size() <= allowed, "Broken images: " + bad.size() + " (allowed " + allowed + ")");
    }
    
    
    @Then("at least {int} percent of images should have alt text")
    public void altText(int percent) {
        List<Object> r = jsList(
            "var t=0,a=0;Array.from(document.images).forEach(function(i){"
          + "var b=i.getBoundingClientRect();if(b.width>50&&b.height>50){t++;"
          + "var alt=i.getAttribute('alt');if(alt&&alt.trim().length>0){a++;}}});return [t,a];");
        int total = ((Number) r.get(0)).intValue();
        int withAlt = ((Number) r.get(1)).intValue();
        double pct = total == 0 ? 0 : withAlt * 100.0 / total;
        System.out.println("Images with alt text : " + withAlt + " of " + total + " (" + Math.round(pct) + "%)");
        Assert.assertTrue(total > 0, "No images found");
        Assert.assertTrue(pct >= percent, "Only " + Math.round(pct) + "% of images have alt text");
    }
    
    
    
    @Then("at least {int} product images should be loaded")
    public void productImagesLoaded(int min) {
        Object o = js().executeScript(
            "return Array.from(document.images).filter(function(i){var r=i.getBoundingClientRect();"
          + "return i.complete&&i.naturalWidth>100&&r.width>50;}).length;");
        int n = ((Number) o).intValue();
        System.out.println("Loaded images : " + n);
        Assert.assertTrue(n >= min, "Only " + n + " loaded images, expected at least " + min);
    }
    
    
    @Then("at least {int} prices should be shown with the rupee symbol")
    public void pricesShown(int min) {
        Pattern p = Pattern.compile("^\\s*₹\\s*[\\d,]+");
        int n = 0;
        for (String line : bodyText().split("\\r?\\n")) {
            Matcher m = p.matcher(line);
            if (m.find()) n++;
        }
        System.out.println("Price lines : " + n);
        Assert.assertTrue(n >= min, "Only " + n + " prices found, expected at least " + min);
    }
    
    @Then("no visible text should be smaller than {int} px")
    public void noTinyText(int minPx) {
        List<Object> bad = jsList(
            "var min=arguments[0],bad=[],seen=new Set();"
          + "var w=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT);var n;"
          + "while((n=w.nextNode())){var t=n.nodeValue.trim();if(!t)continue;var el=n.parentElement;"
          + "if(!el||seen.has(el))continue;seen.add(el);var tag=el.tagName;"
          + "if(tag==='SCRIPT'||tag==='STYLE'||tag==='NOSCRIPT')continue;"
          + "var r=el.getBoundingClientRect();var cs=getComputedStyle(el);"
          + "if(r.width<1||r.height<1||cs.visibility==='hidden'||cs.display==='none')continue;"
          + "var fs=parseFloat(cs.fontSize);if(fs<min){bad.push(fs+'px: '+t.substring(0,40));}}"
          + "return bad;", minPx);
        System.out.println("Text below " + minPx + "px : " + bad.size());
        for (int i = 0; i < Math.min(10, bad.size()); i++) System.out.println("  " + bad.get(i));
        Assert.assertTrue(bad.isEmpty(), bad.size() + " text elements are smaller than " + minPx + "px");
    }

    
    @Then("the page language attribute should be set")
    public void langSet() {
        Object o = js().executeScript("return document.documentElement.getAttribute('lang');");
        System.out.println("html lang : " + o);
        Assert.assertTrue(o != null && !o.toString().trim().isEmpty(), "html lang attribute is missing");
    }
    
    @Then("the meta viewport tag should be set")
    public void viewportMeta() {
        Object o = js().executeScript("return document.querySelector('meta[name=viewport]')!==null;");
        Assert.assertTrue(Boolean.TRUE.equals(o), "meta viewport tag is missing");
    }
    
    
    @Then("pressing Tab should move focus onto interactive elements")
    public void tabFocus() {
        int interactive = 0;
        for (int i = 0; i < 6; i++) {
            new Actions(d()).sendKeys(Keys.TAB).perform();
            Object tag = js().executeScript("var e=document.activeElement;return e?e.tagName:'';");
            String t = tag == null ? "" : tag.toString();
            System.out.println("Tab " + (i + 1) + " -> " + t);
            if (t.equals("A") || t.equals("BUTTON") || t.equals("INPUT") || t.equals("SELECT")
                    || t.equals("TEXTAREA")) interactive++;
        }
        Assert.assertTrue(interactive >= 3, "Tab reached only " + interactive + " interactive elements");
    }
    
    
    @Then("the page should not scroll horizontally")
    public void noHorizontalScroll() {
        List<Object> r = jsList("return [document.documentElement.scrollWidth, window.innerWidth];");
        long sw = ((Number) r.get(0)).longValue();
        long iw = ((Number) r.get(1)).longValue();
        System.out.println("scrollWidth=" + sw + " innerWidth=" + iw);
        Assert.assertTrue(sw <= iw + 5, "Page scrolls sideways: scrollWidth " + sw + " > innerWidth " + iw);
    }
    
    
    @Then("the ADD TO CART button should be visible and enabled")
    public void addToCartVisible() {
        By by = By.xpath("//button[contains(translate(normalize-space(.),'" + LOWER + "','" + UPPER
                + "'),'ADD TO CART')]");
        Assert.assertTrue(waitDisplayed(by, 15), "ADD TO CART button not visible");
        WebElement b = firstDisplayed(by);
        Assert.assertTrue(b.isEnabled(), "ADD TO CART button is disabled");
    }
    
    
    @Then("I save a screenshot named {string}")
    public void saveShot(String name) throws Exception {
        js().executeScript("window.scrollTo(0, 0);");
        pause(500);
        File shot = ((TakesScreenshot) d()).getScreenshotAs(OutputType.FILE);
        Files.createDirectories(Paths.get("target", "ui"));
        String safe = name.replaceAll("[^A-Za-z0-9._-]", "_");
        Files.copy(shot.toPath(), Paths.get("target", "ui", safe + ".png"), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved : target/ui/" + safe + ".png");
    }

}
