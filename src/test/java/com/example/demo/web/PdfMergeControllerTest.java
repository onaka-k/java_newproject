package com.example.demo.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.demo.service.MultipartPdfMergeService;
import com.example.demo.service.PdfMergeResult;
import com.example.demo.service.PdfMergeSessionStore;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PdfMergeController.class)
class PdfMergeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MultipartPdfMergeService multipartPdfMergeService;

    @MockBean
    private PdfMergeSessionStore pdfMergeSessionStore;

    @Test
    @WithMockUser
    void show_returnsView() throws Exception {
        mockMvc.perform(get("/portal/pdf-merge"))
                .andExpect(status().isOk())
                .andExpect(view().name("pdf-merge"))
                .andExpect(model().attributeExists("pdfMergeForm"));
    }

    @Test
    @WithMockUser
    void merge_returnsResultViewAndDownloadEndpoint() throws Exception {
        Map<String, PdfMergeResult> store = new LinkedHashMap<>();
        when(pdfMergeSessionStore.getOrCreate(anyMap())).thenReturn(store);
        when(multipartPdfMergeService.mergeUploadedFiles(anyList()))
                .thenReturn(new PdfMergeResult("pdf-bytes".getBytes(StandardCharsets.UTF_8), List.of("log1"), 1));

        MockMultipartFile file = new MockMultipartFile("files", "sample.pdf", "application/pdf", "%PDF-1.4".getBytes(StandardCharsets.UTF_8));

        String token = mockMvc.perform(multipart("/portal/pdf-merge").file(file).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("pdf-merge"))
                .andExpect(model().attributeExists("resultToken"))
                .andExpect(model().attributeExists("downloadUrl"))
                .andReturn()
                .getModelAndView()
                .getModel()
                .get("resultToken")
                .toString();

        assertThat(store).containsKey(token);

        mockMvc.perform(get("/portal/pdf-merge/download/{token}", token))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(content().bytes("pdf-bytes".getBytes(StandardCharsets.UTF_8)));
    }
}