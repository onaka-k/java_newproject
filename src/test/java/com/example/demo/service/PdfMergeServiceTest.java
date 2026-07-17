package com.example.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

class PdfMergeServiceTest {

    private final PdfMergeService pdfMergeService = new PdfMergeService();

    @Test
    void merge_preservesPdfPagesAndConvertsImages() throws Exception {
        byte[] pdfBytes = createPdfBytes(2);
        byte[] imageBytes = createPngBytes();

        PdfMergeResult result = pdfMergeService.merge(List.of(
                new Base64DocumentInput("sample.pdf", "application/pdf", Base64.getEncoder().encodeToString(pdfBytes)),
                new Base64DocumentInput("sample.png", "image/png", Base64.getEncoder().encodeToString(imageBytes))));

        try (PDDocument merged = Loader.loadPDF(result.mergedPdfBytes())) {
            assertThat(merged.getNumberOfPages()).isEqualTo(3);
        }

        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.logs()).hasSize(2);
        assertThat(result.logs().get(0)).contains("sample.pdf");
        assertThat(result.logs().get(1)).contains("sample.png");
    }

    @Test
    void merge_rejectsInvalidBase64() {
        assertThatThrownBy(() -> pdfMergeService.merge(List.of(
                new Base64DocumentInput("broken.pdf", "application/pdf", "not-base64"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("BASE64");
    }

    @Test
    void merge_rejectsEmptyInput() {
        assertThatThrownBy(() -> pdfMergeService.merge(List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1件以上");
    }

    private byte[] createPdfBytes(int pageCount) throws Exception {
        try (PDDocument document = new PDDocument()) {
            for (int i = 0; i < pageCount; i++) {
                document.addPage(new PDPage());
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] createPngBytes() throws Exception {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                image.setRGB(x, y, Color.BLUE.getRGB());
            }
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", outputStream);
        return outputStream.toByteArray();
    }
}