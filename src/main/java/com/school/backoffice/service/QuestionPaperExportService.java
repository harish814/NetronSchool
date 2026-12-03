package com.school.backoffice.service;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.model.QuestionPaperSection;
import com.school.backoffice.model.QuestionPaperQuestion;
import com.school.backoffice.model.Question;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionPaperExportService {

    public byte[] exportToPdf(QuestionPaper paper) {
        // In a real implementation, use iText or Apache PDFBox
        // This is a placeholder that returns HTML that can be converted to PDF
        String html = generateHtml(paper);
        return html.getBytes();
    }

    public byte[] exportToWord(QuestionPaper paper) {
        // In a real implementation, use Apache POI
        String html = generateHtml(paper);
        return html.getBytes();
    }

    public byte[] exportToJson(QuestionPaper paper) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsBytes(paper);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export to JSON", e);
        }
    }

    public byte[] exportToMarkdown(QuestionPaper paper) {
        StringBuilder md = new StringBuilder();
        md.append("# ").append(paper.getTitle()).append("\n\n");
        
        if (paper.getDescription() != null) {
            md.append(paper.getDescription()).append("\n\n");
        }
        
        md.append("**Subject:** ").append(paper.getSubject()).append("\n");
        md.append("**Duration:** ").append(paper.getDurationMinutes()).append(" minutes\n");
        md.append("**Total Marks:** ").append(paper.getTotalMarks()).append("\n");
        md.append("**Passing Marks:** ").append(paper.getPassingMarks()).append("\n\n");
        
        if (paper.getInstructions() != null) {
            md.append("## Instructions\n\n").append(paper.getInstructions()).append("\n\n");
        }
        
        for (QuestionPaperSection section : paper.getSections()) {
            md.append("## Section: ").append(section.getName()).append("\n\n");
            
            if (section.getDescription() != null) {
                md.append(section.getDescription()).append("\n\n");
            }
            
            md.append("**Marks:** ").append(section.getSectionMarks()).append("\n");
            if (section.getTimeLimitMinutes() != null) {
                md.append("**Time Limit:** ").append(section.getTimeLimitMinutes()).append(" minutes\n");
            }
            md.append("\n");
            
            for (QuestionPaperQuestion qpq : section.getQuestions()) {
                Question q = qpq.getQuestion();
                md.append("### Q").append(qpq.getQuestionOrder()).append(" (").append(qpq.getAssignedMarks()).append(" marks)\n\n");
                md.append(q.getQuestionText()).append("\n\n");
                
                if (q.getType() == Question.QuestionType.MULTIPLE_CHOICE || q.getType() == Question.QuestionType.MULTIPLE_RESPONSE) {
                    int optNum = 1;
                    for (String option : q.getOptions()) {
                        md.append(optNum++).append(". ").append(option).append("\n");
                    }
                    md.append("\n");
                }
                
                if (q.getExplanation() != null) {
                    md.append("*Explanation:* ").append(q.getExplanation()).append("\n\n");
                }
            }
        }
        
        return md.toString().getBytes();
    }

    private String generateHtml(QuestionPaper paper) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        html.append("<title>").append(paper.getTitle()).append("</title>");
        html.append("<style>body{font-family:Arial,sans-serif;margin:40px;} h1{color:#333;} h2{color:#666;border-bottom:1px solid #eee;padding-bottom:5px;} .question{margin:20px 0;padding:15px;border:1px solid #ddd;border-radius:5px;} .marks{color:#999;font-size:0.9em;} .options{margin-left:20px;} .explanation{background:#f9f9f9;padding:10px;margin-top:10px;border-radius:3px;font-style:italic;}</style>");
        html.append("</head><body>");
        
        html.append("<h1>").append(paper.getTitle()).append("</h1>");
        
        if (paper.getDescription() != null) {
            html.append("<p>").append(paper.getDescription()).append("</p>");
        }
        
        html.append("<p><strong>Subject:</strong> ").append(paper.getSubject()).append("</p>");
        html.append("<p><strong>Duration:</strong> ").append(paper.getDurationMinutes()).append(" minutes</p>");
        html.append("<p><strong>Total Marks:</strong> ").append(paper.getTotalMarks()).append("</p>");
        html.append("<p><strong>Passing Marks:</strong> ").append(paper.getPassingMarks()).append("</p>");
        
        if (paper.getInstructions() != null) {
            html.append("<h2>Instructions</h2><p>").append(paper.getInstructions()).append("</p>");
        }
        
        for (QuestionPaperSection section : paper.getSections()) {
            html.append("<h2>Section: ").append(section.getName()).append("</h2>");
            
            if (section.getDescription() != null) {
                html.append("<p>").append(section.getDescription()).append("</p>");
            }
            
            html.append("<p><strong>Marks:</strong> ").append(section.getSectionMarks()).append("</p>");
            if (section.getTimeLimitMinutes() != null) {
                html.append("<p><strong>Time Limit:</strong> ").append(section.getTimeLimitMinutes()).append(" minutes</p>");
            }
            
            for (QuestionPaperQuestion qpq : section.getQuestions()) {
                Question q = qpq.getQuestion();
                html.append("<div class='question'>");
                html.append("<h3>Q").append(qpq.getQuestionOrder()).append(" <span class='marks'>(").append(qpq.getAssignedMarks()).append(" marks)</span></h3>");
                html.append("<p>").append(q.getQuestionText()).append("</p>");
                
                if (q.getType() == Question.QuestionType.MULTIPLE_CHOICE || q.getType() == Question.QuestionType.MULTIPLE_RESPONSE) {
                    html.append("<div class='options'>");
                    int optNum = 1;
                    for (String option : q.getOptions()) {
                        html.append("<p>").append(optNum++).append(". ").append(option).append("</p>");
                    }
                    html.append("</div>");
                }
                
                if (q.getExplanation() != null) {
                    html.append("<div class='explanation'><strong>Explanation:</strong> ").append(q.getExplanation()).append("</div>");
                }
                
                html.append("</div>");
            }
        }
        
        html.append("</body></html>");
        return html.toString();
    }
}
