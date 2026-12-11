package com.stevemadden.listeners;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.openqa.selenium.WebDriverException;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer  implements IRetryAnalyzer {
	
    static final Map<String, Integer> ATTEMPTS = new ConcurrentHashMap<>();

    private static final int MAX_RETRIES = Integer.getInteger("retry.count", 2);
    private static final boolean RETRY_ASSERTIONS = Boolean.getBoolean("retry.assertions");
    
    static String key(ITestResult r) {
        Object[] params = r.getParameters();
        int id = (params != null && params.length > 0) ? System.identityHashCode(params[0]) : 0;
        return r.getTestClass().getName() + "." + r.getName() + Arrays.toString(params) + "#" + id;
    }
    
    static String label(ITestResult r) {
        return Arrays.toString(r.getParameters());
    }
    
    @Override
    public boolean retry(ITestResult result) {
        String k = key(result);
        int used = ATTEMPTS.getOrDefault(k, 0);

        if (used >= MAX_RETRIES || !isRetryable(result.getThrowable())) {
            return false;
        }
        ATTEMPTS.put(k, used + 1);
        System.out.println("[RETRY] " + label(result) + " | attempt " + (used + 2) + " of " + (MAX_RETRIES + 1)
                + " | cause: " + shortMessage(result.getThrowable()));
        return true;
    }
    
    
    private boolean isRetryable(Throwable t) {
        boolean browser = false;
        boolean assertion = false;
        int depth = 0;
        while (t != null && depth++ < 10) {
            String name = t.getClass().getName();
            if (name.contains("UndefinedStep") || name.contains("Pending")) {
                return false;
            }
            if (t instanceof WebDriverException) browser = true;
            if (t instanceof AssertionError) assertion = true;
            t = t.getCause();
        }
        return browser || (assertion && RETRY_ASSERTIONS);
    }
    
    private String shortMessage(Throwable t) {
        if (t == null) return "unknown";
        String m = String.valueOf(t.getMessage()).split("\\r?\\n")[0];
        return t.getClass().getSimpleName() + ": " + (m.length() > 120 ? m.substring(0, 120) : m);
    }
    

}
