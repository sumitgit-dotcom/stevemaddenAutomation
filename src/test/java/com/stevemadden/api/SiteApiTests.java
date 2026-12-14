package com.stevemadden.api;
import static io.restassured.RestAssured.given;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.response.Response;

public class SiteApiTests extends ApiBase {
	
	 @Test(description = "API01 - Home page responds quickly with HTML")
	    public void homePage() {
	        Response r = get("/");
	        Assert.assertEquals(r.statusCode(), 200, "Home status");
	        Assert.assertTrue(String.valueOf(r.contentType()).contains("text/html"), "Content type: " + r.contentType());
	        Assert.assertTrue(r.asString().length() > 1000, "Home body looks empty");
	        Assert.assertTrue(r.time() < MAX_MS, "Home took " + r.time() + " ms (limit " + MAX_MS + ")");
	    }
	 
	 @DataProvider(name = "pages")
	    public Object[][] pages() {
	        return new Object[][] {
	            {"/collection/women-all"},
	            {"/collection/all-men"},
	            {"/collection/new-women"},
	            {"/collection/new-men"},
	            {"/collection/women-sneakers"},
	            {"/collection/men-boots"},
	            {"/shipping-policy"},
	            {"/contact-us"},
	            {"/auth/login"},
	            {"/product/previx-n-brown-sneakers-96951534"}
	        };
	        
	 }
	 
	 @Test(dataProvider = "pages", description = "API02 - Key pages return 200")
	    public void pagesLoad(String path) {
	        Response r = get(path);
	        Assert.assertEquals(r.statusCode(), 200, path + " status");
	        Assert.assertTrue(r.time() < MAX_MS, path + " took " + r.time() + " ms (limit " + MAX_MS + ")");
	    }
	 
	 @Test(description = "API03 - Unknown page returns 404")
	    public void unknownPage() {
	        Response r = get("/this-page-does-not-exist-9f3a7c");
	        Assert.assertEquals(r.statusCode(), 404, "Unknown page status");
	    }
	 
	 @Test(description = "API04 - HTTP redirects to HTTPS")
	    public void httpRedirectsToHttps() {
	        Response r = given().redirects().follow(false).when().get("http://stevemadden.in/");
	        System.out.println("HTTP -> " + r.statusCode() + " Location: " + r.header("Location"));
	        Assert.assertTrue(r.statusCode() == 301 || r.statusCode() == 302
	                || r.statusCode() == 307 || r.statusCode() == 308, "Redirect status: " + r.statusCode());
	        Assert.assertTrue(String.valueOf(r.header("Location")).startsWith("https://"),
	                "Location: " + r.header("Location"));
	    }
	 
	 @Test(description = "API05 - robots.txt is available")
	    public void robots() {
	        Response r = get("/robots.txt");
	        Assert.assertEquals(r.statusCode(), 200, "robots.txt status");
	        Assert.assertTrue(r.asString().toLowerCase().contains("user-agent"), "robots.txt has no User-agent");
	    }
	 
	 @Test(description = "API06 - sitemap.xml is available")
	    public void sitemap() {
	        Response r = get("/sitemap.xml");
	        Assert.assertEquals(r.statusCode(), 200, "sitemap.xml status");
	        String body = r.asString();
	        Assert.assertTrue(body.contains("<urlset") || body.contains("<sitemapindex"), "Not a sitemap");
	    }

}
