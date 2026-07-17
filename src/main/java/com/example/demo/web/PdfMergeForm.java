package com.example.demo.web;

import org.springframework.web.multipart.MultipartFile;

public class PdfMergeForm {

    private MultipartFile[] files;

    public MultipartFile[] getFiles() {
        return files;
    }

    public void setFiles(MultipartFile[] files) {
        this.files = files;
    }
}