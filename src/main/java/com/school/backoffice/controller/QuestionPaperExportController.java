package com.school.backoffice.controller;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.service.QuestionPaperExportService;
import com.school.backoffice.service.QuestionPaperService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/question-papers/{paperId}/export")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QuestionPaperExportController {
    private final QuestionPaperService paperService;
    private final QuestionPaperExportService exportService;

    @GetMapping("/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long paperId) {
        QuestionPaper paper = paperService.getPaperById(paperId);
        byte[] content = exportService.exportToPdf(paper);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + paper.getTitle() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(content);
    }

    @GetMapping("/word")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<byte[]> exportWord(@PathVariable Long paperId) {
        QuestionPaper paper = paperService.getPaperById(paperId);
        byte[] content = exportService.exportToWord(paper);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + paper.getTitle() + ".docx\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }

    @GetMapping("/json")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<byte[]> exportJson(@PathVariable Long paperId) {
        QuestionPaper paper = paperService.getPaperById(paperId);
        byte[] content = exportService.exportToJson(paper);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + paper.getTitle() + ".json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(content);
    }

    @GetMapping("/markdown")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<byte[]> exportMarkdown(@PathVariable Long paperId) {
        QuestionPaper paper = paperService.getPaperById(paperId);
        byte[] content = exportService.exportToMarkdown(paper);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + paper.getTitle() + ".md\"")
                .contentType(MediaType.TEXT_MARKDOWN)
                .body(content);
    }
}
