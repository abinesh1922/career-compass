package com.careercompass.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Service
public class ResumeParserService {

    /**
     * Extract text from PDF file
     */
    public String extractTextFromPdf(MultipartFile file) throws IOException {
        log.info("Extracting text from PDF file: {}", file.getOriginalFilename());
        
        try (InputStream inputStream = file.getInputStream();
             PDDocument document = org.apache.pdfbox.Loader.loadPDF(inputStream.readAllBytes())) {
            
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            log.info("Successfully extracted {} characters from PDF", text.length());
            return text;
        } catch (IOException e) {
            log.error("Failed to extract text from PDF: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to extract text from PDF: " + e.getMessage());
        }
    }

    /**
     * Extract text from DOCX file
     */
    public String extractTextFromDocx(MultipartFile file) throws IOException {
        log.info("Extracting text from DOCX file: {}", file.getOriginalFilename());
        
        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream)) {
            
            StringBuilder text = new StringBuilder();
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            
            for (XWPFParagraph paragraph : paragraphs) {
                text.append(paragraph.getText()).append("\n");
            }
            
            String result = text.toString();
            log.info("Successfully extracted {} characters from DOCX", result.length());
            return result;
        } catch (IOException e) {
            log.error("Failed to extract text from DOCX: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to extract text from DOCX: " + e.getMessage());
        }
    }

    /**
     * Extract text from resume file (auto-detect format)
     */
    public String extractTextFromResume(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        
        if (filename == null) {
            throw new IOException("File has no name");
        }
        
        String lowercaseFilename = filename.toLowerCase();
        
        if (lowercaseFilename.endsWith(".pdf")) {
            return extractTextFromPdf(file);
        } else if (lowercaseFilename.endsWith(".docx")) {
            return extractTextFromDocx(file);
        } else if (lowercaseFilename.endsWith(".doc")) {
            // For older .doc files, try DOCX parser (may not work for all files)
            return extractTextFromDocx(file);
        } else {
            throw new IOException("Unsupported file format. Only PDF and DOCX are supported.");
        }
    }
}
