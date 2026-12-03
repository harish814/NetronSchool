package com.school.backoffice.service;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.model.QuestionPaperSection;
import com.school.backoffice.model.QuestionPaperQuestion;
import com.school.backoffice.model.Question;
import com.school.backoffice.model.QuestionAttachment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionPaperExportService {

    public byte[] exportToPdf(QuestionPaper paper) {
        String html = generateHtml(paper);
        // In a real implementation, use iText or Apache PDFBox to convert HTML to PDF
        // For now, return HTML that can be converted to PDF by frontend
        return html.getBytes();
    }

    public byte[] exportToWord(QuestionPaper paper) {
        String html = generateHtml(paper);
        // In a real implementation, use Apache POI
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
                
                // Add image instruction for kindergarten questions
                if (q.getIsImageBased() && q.getImageInstruction() != null) {
                    md.append("*Image Instruction:* ").append(q.getImageInstruction()).append("\n\n");
                }
                
                // Add attachments
                if (q.getAttachments() != null && !q.getAttachments().isEmpty()) {
                    md.append("**Attachments:**\n");
                    for (QuestionAttachment attachment : q.getAttachments()) {
                        md.append("- ").append(attachment.getFileName()).append(" (").append(attachment.getFileUrl()).append(")\n");
                        if (attachment.getAltText() != null) {
                            md.append("  *Alt:* ").append(attachment.getAltText()).append("\n");
                        }
                    }
                    md.append("\n");
                }
                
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
        html.append("<style>");
        html.append("body{font-family:Arial,sans-serif;margin:40px;} ");
        html.append("h1{color:#333;} h2{color:#666;border-bottom:1px solid #eee;padding-bottom:5px;} ");
        html.append(".question{margin:20px 0;padding:15px;border:1px solid #ddd;border-radius:5px;} ");
        html.append(".marks{color:#999;font-size:0.9em;} ");
        html.append(".options{margin-left:20px;} ");
        html.append(".explanation{background:#f9f9f9;padding:10px;margin-top:10px;border-radius:3px;font-style:italic;} ");
        html.append(".image-instruction{background:#e8f5e9;padding:10px;margin:10px 0;border-radius:3px;border-left:4px solid #4caf50;} ");
        html.append(".attachment{margin:10px 0;padding:10px;background:#f5f5f5;border-radius:3px;} ");
        html.append(".attachment img{max-width:100%;height:auto;border:1px solid #ddd;} ");
        html.append(".kindergarten-question{background:#fff3e0;border:2px solid #ff9800;} ");
        html.append(".canvas-area{border:2px dashed #999;min-height:300px;background:#fafafa;display:flex;align-items:center;justify-content:center;color:#999;} ");
        html.append("</style>");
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
                boolean isKindergarten = q.isKindergartenQuestion();
                String questionClass = isKindergarten ? "question kindergarten-question" : "question";
                
                html.append("<div class='").append(questionClass).append("'>");
                html.append("<h3>Q").append(qpq.getQuestionOrder()).append(" <span class='marks'>(").append(qpq.getAssignedMarks()).append(" marks)</span></h3>");
                html.append("<p>").append(q.getQuestionText()).append("</p>");
                
                // Image instruction for kindergarten
                if (q.getIsImageBased() && q.getImageInstruction() != null) {
                    html.append("<div class='image-instruction'><strong>🎨 Activity:</strong> ").append(q.getImageInstruction()).append("</div>");
                }
                
                // Attachments/Images
                if (q.getAttachments() != null && !q.getAttachments().isEmpty()) {
                    html.append("<div class='attachments'>");
                    for (QuestionAttachment attachment : q.getAttachments()) {
                        if (attachment.isImage()) {
                            html.append("<div class='attachment'>");
                            if (attachment.getAltText() != null) {
                                html.append("<p><em>").append(attachment.getAltText()).append("</em></p>");
                            }
                            html.append("<img src='").append(attachment.getThumbnailOrOriginal()).append("' alt='").append(attachment.getFileName()).append("' style='max-width:100%;height:auto;'/>");
                            html.append("<p><small>").append(attachment.getFileName()).append("</small></p>");
                            html.append("</div>");
                        } else {
                            html.append("<div class='attachment'><a href='").append(attachment.getFileUrl()).append("' target='_blank'>📎 ").append(attachment.getFileName()).append("</a></div>");
                        }
                    }
                    html.append("</div>");
                }
                
                // Drawing canvas for sketch questions
                if (q.isDrawingQuestion()) {
                    html.append("<div class='canvas-area' style='width:").append(q.getCanvasWidth() != null ? q.getCanvasWidth() : 800).append("px;height:").append(q.getCanvasHeight() != null ? q.getCanvasHeight() : 600).append("px;'>");
                    if (q.getBackgroundImageUrl() != null) {
                        html.append("<img src='").append(q.getBackgroundImageUrl()).append("' style='opacity:0.3;max-width:100%;max-height:100%;'/>");
                    }
                    html.append("<span>Drawing Area - ").append(q.getImageInstruction() != null ? q.getImageInstruction() : "Sketch your answer").append("</span>");
                    html.append("</div>");
                }
                
                // Options for MCQ
                if (q.getType() == Question.QuestionType.MULTIPLE_CHOICE || q.getType() == Question.QuestionType.MULTIPLE_RESPONSE) {
                    html.append("<div class='options'>");
                    int optNum = 1;
                    for (String option : q.getOptions()) {
                        html.append("<p>").append(optNum++).append(". ").append(option).append("</p>");
                    }
                    html.append("</div>");
                }
                
                // Image matching display
                if (q.isImageMatchingQuestion() && q.getAttachments() != null) {
                    html.append("<div class='image-matching'>");
                    html.append("<p><strong>Match the following:</strong></p>");
                    // Display images in a grid for matching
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
