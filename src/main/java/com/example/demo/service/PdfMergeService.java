package com.example.demo.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PdfMergeService {

    public PdfMergeResult merge(List<Base64DocumentInput> inputs) {
        if (inputs == null || inputs.isEmpty()) {
            throw new IllegalArgumentException("アップロードファイルを1件以上指定してください。");
        }

        List<String> logs = new ArrayList<>();
        int totalPages = 0;

        try (PDDocument mergedDocument = new PDDocument()) {
            PDFMergerUtility mergerUtility = new PDFMergerUtility();

            for (int index = 0; index < inputs.size(); index++) {
                Base64DocumentInput input = inputs.get(index);
                byte[] rawBytes = decodeBase64(input.base64Content());
                DocumentKind kind = detectKind(input, rawBytes);

                if (kind == DocumentKind.PDF) {
                    try (PDDocument document = Loader.loadPDF(rawBytes)) {
                        int pageCount = document.getNumberOfPages();
                        mergerUtility.appendDocument(mergedDocument, document);
                        totalPages += pageCount;
                        logs.add(formatLog(index + 1, input.fileName(), "PDF", pageCount));
                    } catch (IOException ex) {
                        throw new IllegalArgumentException("PDFを読み込めませんでした: " + safeName(input.fileName()), ex);
                    }
                    continue;
                }

                try (PDDocument imageDocument = Loader.loadPDF(convertImageToPdfBytes(rawBytes, input.fileName()))) {
                    mergerUtility.appendDocument(mergedDocument, imageDocument);
                }
                totalPages += 1;
                logs.add(formatLog(index + 1, input.fileName(), "画像", 1));
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            mergedDocument.save(outputStream);
            return new PdfMergeResult(outputStream.toByteArray(), logs, totalPages);
        } catch (IOException ex) {
            throw new IllegalArgumentException("PDFの結合に失敗しました。", ex);
        }
    }

    private byte[] decodeBase64(String base64Content) {
        if (!StringUtils.hasText(base64Content)) {
            throw new IllegalArgumentException("BASE64文字列が空です。");
        }

        String normalized = base64Content.trim().replaceAll("\\s+", "");
        int commaIndex = normalized.indexOf(',');
        if (normalized.startsWith("data:") && commaIndex >= 0) {
            normalized = normalized.substring(commaIndex + 1);
        }

        try {
            return Base64.getDecoder().decode(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("BASE64文字列をデコードできませんでした。", ex);
        }
    }

    private DocumentKind detectKind(Base64DocumentInput input, byte[] rawBytes) {
        String contentType = input.contentType() == null ? "" : input.contentType().toLowerCase(Locale.ROOT);
        String fileName = input.fileName() == null ? "" : input.fileName().toLowerCase(Locale.ROOT);

        if (isPdfMagic(rawBytes) || contentType.contains("pdf") || fileName.endsWith(".pdf")) {
            return DocumentKind.PDF;
        }

        if (contentType.startsWith("image/") || fileName.matches(".*\\.(png|jpg|jpeg|gif|bmp|webp)$")) {
            return DocumentKind.IMAGE;
        }

        try {
            if (ImageIO.read(new java.io.ByteArrayInputStream(rawBytes)) != null) {
                return DocumentKind.IMAGE;
            }
        } catch (IOException ignored) {
            // 形式判定のための確認なので、ここでは失敗を続行する。
        }

        throw new IllegalArgumentException("対応していないファイル形式です: " + safeName(input.fileName()));
    }

    private boolean isPdfMagic(byte[] rawBytes) {
        return rawBytes.length >= 4
                && rawBytes[0] == '%'
                && rawBytes[1] == 'P'
                && rawBytes[2] == 'D'
                && rawBytes[3] == 'F';
    }

    private byte[] convertImageToPdfBytes(byte[] imageBytes, String fileName) {
        try {
            java.awt.image.BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (bufferedImage == null) {
                throw new IllegalArgumentException("画像を読み込めませんでした: " + safeName(fileName));
            }

            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);

                PDImageXObject imageObject = LosslessFactory.createFromImage(document, bufferedImage);
                PDRectangle mediaBox = page.getMediaBox();

                float margin = 36f;
                float availableWidth = mediaBox.getWidth() - margin * 2;
                float availableHeight = mediaBox.getHeight() - margin * 2;
                float scale = Math.min(availableWidth / bufferedImage.getWidth(), availableHeight / bufferedImage.getHeight());
                float drawWidth = bufferedImage.getWidth() * scale;
                float drawHeight = bufferedImage.getHeight() * scale;
                float x = (mediaBox.getWidth() - drawWidth) / 2;
                float y = (mediaBox.getHeight() - drawHeight) / 2;

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.drawImage(imageObject, x, y, drawWidth, drawHeight);
                }

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                document.save(outputStream);
                return outputStream.toByteArray();
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("画像をPDFに変換できませんでした: " + safeName(fileName), ex);
        }
    }

    private String formatLog(int index, String fileName, String kind, int pageCount) {
        return String.format("%02d. %s を %s として読み込みました（%dページ）", index, safeName(fileName), kind, pageCount);
    }

    private String safeName(String fileName) {
        return StringUtils.hasText(fileName) ? fileName : "未指定ファイル";
    }

    private enum DocumentKind {
        PDF,
        IMAGE
    }
}