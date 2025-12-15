package com.careercompass.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class ResumeExtractionService {

    /**
     * Extract text content from resume file
     */
    public String extractTextFromResume(String filePath) {
        File file = new File(filePath);
        String fileName = file.getName().toLowerCase();

        try {
            if (fileName.endsWith(".pdf")) {
                return extractTextFromPDF(file);
            } else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
                return extractTextUsingTika(file);
            } else {
                throw new IllegalArgumentException("Unsupported file type");
            }
        } catch (Exception e) {
            log.error("Failed to extract text from resume: {}", filePath, e);
            return "";
        }
    }

    /**
     * Extract text from PDF using PDFBox
     */
    private String extractTextFromPDF(File file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("Extracted {} characters from PDF", text.length());
            return text;
        }
    }

    /**
     * Extract text from DOC/DOCX using Tika
     */
    private String extractTextUsingTika(File file) throws IOException, TikaException, SAXException {
        try (InputStream stream = new FileInputStream(file)) {
            BodyContentHandler handler = new BodyContentHandler(-1); // No limit
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();
            AutoDetectParser parser = new AutoDetectParser();
            
            parser.parse(stream, handler, metadata, context);
            String text = handler.toString();
            log.info("Extracted {} characters using Tika", text.length());
            return text;
        }
    }

    /**
     * Extract skills from resume text using keyword matching
     */
    public Set<String> extractSkills(String resumeText) {
        Set<String> extractedSkills = new HashSet<>();
        String lowerText = resumeText.toLowerCase();

        // Common programming languages and technologies
        String[] skillKeywords = {
            // Programming Languages
            "java", "python", "javascript", "typescript", "c\\+\\+", "c#", "php", "ruby",
            "go", "rust", "swift", "kotlin", "scala", "r", "matlab", "perl",
            
            // Web Technologies
            "html", "css", "react", "angular", "vue", "node\\.js", "express",
            "spring boot", "spring", "django", "flask", "asp\\.net", "laravel",
            
            // Databases
            "sql", "mysql", "postgresql", "mongodb", "redis", "elasticsearch",
            "oracle", "sql server", "cassandra", "dynamodb",
            
            // Cloud & DevOps
            "aws", "azure", "gcp", "docker", "kubernetes", "jenkins", "git",
            "ci/cd", "terraform", "ansible", "linux", "unix",
            
            // Data Science & AI
            "machine learning", "deep learning", "tensorflow", "pytorch",
            "pandas", "numpy", "scikit-learn", "nlp", "computer vision",
            
            // Mobile
            "android", "ios", "react native", "flutter", "xamarin",
            
            // Testing
            "junit", "testng", "selenium", "cucumber", "jest", "mocha",
            
            // Other Technologies
            "microservices", "rest api", "graphql", "kafka", "rabbitmq",
            "agile", "scrum", "jira", "maven", "gradle"
        };

        for (String skill : skillKeywords) {
            Pattern pattern = Pattern.compile("\\b" + skill + "\\b", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(lowerText);
            if (matcher.find()) {
                // Normalize skill name
                extractedSkills.add(normalizeSkillName(skill));
            }
        }

        log.info("Extracted {} skills from resume", extractedSkills.size());
        return extractedSkills;
    }

    /**
     * Extract years of experience from resume text
     */
    public Integer extractExperience(String resumeText) {
        // Pattern to match "X years of experience" or "X+ years"
        Pattern pattern = Pattern.compile("(\\d+)\\+?\\s*(years?|yrs?)(\\s+of\\s+experience)?", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(resumeText);

        int maxExperience = 0;
        while (matcher.find()) {
            try {
                int years = Integer.parseInt(matcher.group(1));
                maxExperience = Math.max(maxExperience, years);
            } catch (NumberFormatException e) {
                // Ignore invalid numbers
            }
        }

        log.info("Extracted experience: {} years", maxExperience);
        return maxExperience > 0 ? maxExperience : null;
    }

    /**
     * Normalize skill name for consistent comparison
     */
    private String normalizeSkillName(String skill) {
        // Remove special regex characters and capitalize properly
        skill = skill.replace("\\+\\+", "++")
                    .replace("\\.", ".")
                    .replace("\\#", "#");
        
        // Capitalize common abbreviations
        if (skill.matches("[a-z]{2,5}")) {
            return skill.toUpperCase();
        }
        
        // Title case for multi-word skills
        String[] words = skill.split("\\s+");
        StringBuilder normalized = new StringBuilder();
        for (String word : words) {
            if (!normalized.isEmpty()) {
                normalized.append(" ");
            }
            normalized.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1).toLowerCase());
        }
        
        return normalized.toString();
    }
}
