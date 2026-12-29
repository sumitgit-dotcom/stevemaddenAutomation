package com.stevemadden.stepdefs;
import io.cucumber.java.After;

public class UiHooks {
	@After(order = 0)
    public void closeBrowser() {
        Ui.quit();
    } 

}
