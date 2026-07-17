package com.example.demo.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MultipartPdfMergeService {

    private final PdfMergeService pdfMergeService;

    public MultipartPdfMergeService(PdfMergeService pdfMergeService) {
        this.pdfMergeService = pdfMergeService;
    }

    public PdfMergeResult mergeUploadedFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("アップロードファイルを1件以上指定してください。");
        }

        List<Base64DocumentInput> inputs = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }

            try {
                String base64Content = Base64.getEncoder().encodeToString(file.getBytes());
                inputs.add(new Base64DocumentInput(file.getOriginalFilename(), file.getContentType(), base64Content));
            } catch (IOException ex) {
                throw new IllegalArgumentException("ファイルを読み込めませんでした: " + file.getOriginalFilename(), ex);
            }
        }

        if (inputs.isEmpty()) {
            throw new IllegalArgumentException("アップロードファイルを1件以上指定してください。");
        }

        return pdfMergeService.merge(inputs);
    }
}