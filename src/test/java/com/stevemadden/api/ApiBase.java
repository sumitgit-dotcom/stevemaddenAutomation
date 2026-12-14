package com.stevemadden.api;

import static io.restassured.RestAssured.given;

import org.testng.annotations.BeforeClass;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
public abstract class ApiBase {
	protected static final String BASE = System.getProperty("api.base", "https://stevemadden.in");
    protected static final long MAX_MS = Long.getLong("api.maxMs", 5000L);
    
    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = BASE;
        RestAssured.config = RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 15000)
                        .setParam("http.socket.timeout", 30000));
    }
    
    protected Response get(String path) {
        Response r = given()
                .header("User-Agent", "Mozilla/5.0 (SteveMadden-API-Tests)")
                .redirects().follow(true)
                .when().get(path);
        System.out.println("GET " + path + " -> " + r.statusCode() + " in " + r.time() + " ms");
        return r;
    }

}
