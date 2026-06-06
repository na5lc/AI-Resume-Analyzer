package com.resumeanalyzer.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@Component
public class ResumeParserUtil {

    /**
     * Extracts plain text from an uploaded resume file.
     * Supports: PDF, DOCX, DOC, TXT
     */
    public String extractText(MultipartFile file) throws IOException {
        String originalName = Objects.requireNonNull(file.getOriginalFilename(), "File name is null").toLowerCase();

        if (originalName.endsWith(".pdf")) {
            return extractFromPdf(file.getInputStream());
        } else if (originalName.endsWith(".docx")) {
            return extractFromDocx(file.getInputStream());
        } else if (originalName.endsWith(".txt")) {
            return extractFromTxt(file.getInputStream());
        } else {
            throw new IllegalArgumentException("Unsupported file type. Please upload PDF, DOCX, or TXT.");
        }
    }

    private String extractFromPdf(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document).trim();
        }
    }

    private String extractFromDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph para : paragraphs) {
                sb.append(para.getText()).append("\n");
            }
            return sb.toString().trim();
        }
    }

    private String extractFromTxt(InputStream inputStream) throws IOException {
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
    }
}
