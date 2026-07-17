package com.example.demo.web;

import com.example.demo.service.MultipartPdfMergeService;
import com.example.demo.service.PdfMergeResult;
import com.example.demo.service.PdfMergeSessionStore;
import jakarta.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class PdfMergeController {

    private final MultipartPdfMergeService multipartPdfMergeService;
    private final PdfMergeSessionStore pdfMergeSessionStore;

    public PdfMergeController(MultipartPdfMergeService multipartPdfMergeService, PdfMergeSessionStore pdfMergeSessionStore) {
        this.multipartPdfMergeService = multipartPdfMergeService;
        this.pdfMergeSessionStore = pdfMergeSessionStore;
    }

    @GetMapping("/portal/pdf-merge")
    public String show(Model model) {
        if (!model.containsAttribute("pdfMergeForm")) {
            model.addAttribute("pdfMergeForm", new PdfMergeForm());
        }
        return "pdf-merge";
    }

    @PostMapping(value = "/portal/pdf-merge", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String merge(@ModelAttribute PdfMergeForm pdfMergeForm, Model model, HttpSession session) {
        MultipartFile[] files = pdfMergeForm.getFiles();
        if (files == null || files.length == 0) {
            model.addAttribute("errorMessage", "PDFまたは画像ファイルを1件以上選択してください。");
            model.addAttribute("pdfMergeForm", pdfMergeForm);
            return "pdf-merge";
        }

        try {
            PdfMergeResult result = multipartPdfMergeService.mergeUploadedFiles(Arrays.asList(files));
            String token = UUID.randomUUID().toString();
            pdfMergeSessionStore.getOrCreate(getSessionMap(session)).put(token, result);

            model.addAttribute("pdfMergeForm", pdfMergeForm);
            model.addAttribute("resultToken", token);
            model.addAttribute("downloadUrl", "/portal/pdf-merge/download/" + token);
            model.addAttribute("logLines", result.logs());
            model.addAttribute("totalPages", result.totalPages());
            model.addAttribute("fileCount", files.length);
            return "pdf-merge";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pdfMergeForm", pdfMergeForm);
            return "pdf-merge";
        }
    }

    @GetMapping("/portal/pdf-merge/download/{token}")
    public ResponseEntity<byte[]> download(@PathVariable String token, HttpSession session) {
        Map<String, PdfMergeResult> sessionStore = pdfMergeSessionStore.getOrCreate(getSessionMap(session));
        // 別タブ表示後の「保存」で同じURLが再取得されるため、ここでは削除しない。
        PdfMergeResult result = sessionStore.get(token);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }

        String fileName = StringUtils.hasText(token) ? "merged-" + token + ".pdf" : "merged-document.pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(result.mergedPdfBytes());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getSessionMap(HttpSession session) {
        Object value = session.getAttribute(PdfMergeSessionStore.SESSION_KEY);
        if (value instanceof Map<?, ?> existingMap) {
            return (Map<String, Object>) existingMap;
        }

        Map<String, Object> sessionMap = new java.util.LinkedHashMap<>();
        session.setAttribute(PdfMergeSessionStore.SESSION_KEY, sessionMap);
        return sessionMap;
    }
}