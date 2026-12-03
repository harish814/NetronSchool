package com.school.backoffice.scheduler;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.repository.QuestionPaperRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataMaintenanceScheduler {

    private final QuestionPaperRepository paperRepository;

    @Scheduled(cron = "0 0 2 * * *") // Daily at 2 AM
    @Transactional
    public void archiveExpiredPapers() {
        LocalDateTime now = LocalDateTime.now();
        List<QuestionPaper> expiredPapers = paperRepository.findByStatusAndExamEndDateBefore(
                QuestionPaper.PaperStatus.PUBLISHED, now);
        
        for (QuestionPaper paper : expiredPapers) {
            paper.setStatus(QuestionPaper.PaperStatus.EXPIRED);
            paperRepository.save(paper);
        }
        
        if (!expiredPapers.isEmpty()) {
            log.info("Archived {} expired question papers", expiredPapers.size());
        }
    }

    @Scheduled(cron = "0 0 3 * * 0") // Weekly on Sunday at 3 AM
    @Transactional
    public void cleanupOldDrafts() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(90);
        List<QuestionPaper> oldDrafts = paperRepository.findByStatusAndUpdatedAtBefore(
                QuestionPaper.PaperStatus.DRAFT, cutoff);
        
        for (QuestionPaper paper : oldDrafts) {
            paper.setStatus(QuestionPaper.PaperStatus.ARCHIVED);
            paperRepository.save(paper);
        }
        
        if (!oldDrafts.isEmpty()) {
            log.info("Archived {} old draft papers", oldDrafts.size());
        }
    }
}
