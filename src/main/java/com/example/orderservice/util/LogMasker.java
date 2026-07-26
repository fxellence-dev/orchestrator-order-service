package com.example.orderservice.util;

public class LogMasker {
    
    // Masks credit card numbers, passwords, and similar sensitive data
    public static String maskSensitiveData(String input) {
        if (input == null) return null;
        
        // Example regex pattern to detect and mask credit card numbers
        return input.replaceAll("\b(?:[0-9]{4}[ -]?){3}[0-9]{4}\b", "****-****-****-****")
                    .replaceAll("(?i)(password=|pwd=)[^&]+", "$1[MASKED]");
    }
}