package com.example.demo.service;

import java.util.List;

public record PdfMergeResult(byte[] mergedPdfBytes, List<String> logs, int totalPages) {
}