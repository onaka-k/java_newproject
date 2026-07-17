package com.example.demo.service;

public record Base64DocumentInput(String fileName, String contentType, String base64Content) {
}