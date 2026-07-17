package com.example.demo.service;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PdfMergeSessionStore {

    public static final String SESSION_KEY = "pdfMergeSessionMap";

    @SuppressWarnings("unchecked")
    public Map<String, PdfMergeResult> getOrCreate(Map<String, Object> sessionMap) {
        return (Map<String, PdfMergeResult>) sessionMap.computeIfAbsent(SESSION_KEY, key -> new LinkedHashMap<>());
    }
}