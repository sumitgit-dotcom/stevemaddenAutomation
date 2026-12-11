package com.stevemadden.listeners;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class FlakyTestListener implements ITestListener {
	
	private static final List<String> FLAKY = Collections.synchronizedList(new ArrayList<>());
    private static final List<String> FAILED = Collections.synchronizedList(new ArrayList<>());
    
    @Override
    public void onTestSuccess(ITestResult result) {
        int retries = RetryAnalyzer.ATTEMPTS.getOrDefault(RetryAnalyzer.key(result), 0);
        if (retries > 0) {
            FLAKY.add(RetryAnalyzer.label(result) + " | passed after " + retries + " retry(ies)");
        }
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        int retries = RetryAnalyzer.ATTEMPTS.getOrDefault(RetryAnalyzer.key(result), 0);
        String msg = result.getThrowable() == null ? "" : String.valueOf(result.getThrowable().getMessage())
                .split("\\r?\\n")[0];
        FAILED.add(RetryAnalyzer.label(result) + " | failed after " + retries + " retry(ies) | " + msg);
    }
    
    @Override
    public void onFinish(ITestContext context) {
        List<String> lines = new ArrayList<>();
        lines.add("FLAKY (passed only after a retry): " + FLAKY.size());
        lines.addAll(FLAKY);
        lines.add("");
        lines.add("FAILED (all attempts): " + FAILED.size());
        lines.addAll(FAILED);

        
        lines.forEach(System.out::println);
        try {
            Files.createDirectories(Paths.get("target"));
            Files.write(Paths.get("target", "flaky-report.txt"), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not write flaky report: " + e.getMessage());
        }

}}
