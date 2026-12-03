package com.school.backoffice.service;

import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class FeeReceiptService {
    private final FeeReceiptRepository receiptRepository;
    private final FeePaymentRepository paymentRepository;
    private final FeeInvoiceRepository invoiceRepository;
    private final StudentRepository studentRepository;
    private final FileStorageService fileStorageService;

    public FeeReceipt generateReceipt(Long paymentId, User currentUser) {
        FeePayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));
        
        if (receiptRepository.existsByPayment(payment)) {
            return receiptRepository.findByPayment(payment).get();
        }
        
        FeeReceipt receipt = FeeReceipt.builder()
                .receiptNumber(payment.getReceiptNumber())
                .payment(payment)
                .student(payment.getStudent())
                .invoice(payment.getInvoice())
                .generatedAt(LocalDateTime.now())
                .generatedBy(currentUser.getId())
                .receiptData(buildReceiptData(payment))
                .build();
        
        FeeReceipt saved = receiptRepository.save(receipt);
        
        // Generate PDF asynchronously
        generateReceiptPdf(saved);
        
        payment.setReceiptGenerated(true);
        payment.setReceiptGeneratedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        
        return saved;
    }

    public FeeReceipt getReceiptById(Long id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Receipt not found with id: " + id));
    }

    public FeeReceipt getReceiptByNumber(String receiptNumber) {
        return receiptRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new EntityNotFoundException("Receipt not found with number: " + receiptNumber));
    }

    public byte[] downloadReceiptPdf(Long receiptId) {
        FeeReceipt receipt = getReceiptById(receiptId);
        
        if (receipt.getPdfGenerated() && receipt.getPdfUrl() != null) {
            try {
                return fileStorageService.loadFileAsBytes(receipt.getPdfUrl());
            } catch (Exception e) {
                // Regenerate if file not found
            }
        }
        
        return generateReceiptPdf(receipt);
    }

    private byte[] generateReceiptPdf(FeeReceipt receipt) {
        String html = generateReceiptHtml(receipt);
        // In real implementation, convert HTML to PDF using iText/Flying Saucer
        byte[] pdfBytes = html.getBytes();
        
        try {
            // Create a simple multipart file for storage using a byte array
            MultipartFile multipartFile = new ByteArrayMultipartFile(pdfBytes, "receipt.pdf");
            String pdfUrl = fileStorageService.storeFile(multipartFile, "receipts/" + receipt.getStudent().getId());
            
            receipt.setPdfGenerated(true);
            receipt.setPdfUrl(pdfUrl);
            receiptRepository.save(receipt);
        } catch (Exception e) {
            // Log error
        }
        
        return pdfBytes;
    }

    private String buildReceiptData(FeePayment payment) {
        Map<String, Object> data = new HashMap<>();
        data.put("receiptNumber", payment.getReceiptNumber());
        data.put("paymentDate", payment.getPaymentDate());
        data.put("amount", payment.getAmount());
        data.put("paymentMode", payment.getPaymentMode());
        data.put("transactionReference", payment.getTransactionReference());
        data.put("studentName", payment.getStudent().getFirstName() + " " + payment.getStudent().getLastName());
        data.put("studentId", payment.getStudent().getId());
        data.put("invoiceNumber", payment.getInvoice().getInvoiceNumber());
        
        // Add allocation details
        List<Map<String, Object>> allocations = new ArrayList<>();
        for (FeePaymentAllocation alloc : payment.getAllocations()) {
            Map<String, Object> allocData = new HashMap<>();
            allocData.put("componentName", alloc.getInvoiceItem().getComponentName());
            allocData.put("amount", alloc.getAllocatedAmount());
            allocations.add(allocData);
        }
        data.put("allocations", allocations);
        
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(data);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String generateReceiptHtml(FeeReceipt receipt) {
        FeePayment payment = receipt.getPayment();
        Student student = receipt.getStudent();
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        html.append("<title>Fee Receipt - ").append(receipt.getReceiptNumber()).append("</title>");
        html.append("<style>");
        html.append("body{font-family:Arial,sans-serif;margin:40px;max-width:800px;margin:0 auto;padding:20px;}");
        html.append(".header{text-align:center;border-bottom:2px solid #333;padding-bottom:20px;margin-bottom:30px;}");
        html.append(".school-name{font-size:24px;font-weight:bold;color:#2c3e50;}");
        html.append(".receipt-title{font-size:18px;color:#7f8c8d;margin-top:10px;}");
        html.append(".receipt-number{font-size:16px;font-weight:bold;color:#e74c3c;}");
        html.append(".details{display:grid;grid-template-columns:1fr 1fr;gap:20px;margin-bottom:30px;}");
        html.append(".detail-group{background:#f8f9fa;padding:15px;border-radius:5px;}");
        html.append(".detail-label{font-weight:bold;color:#34495e;font-size:14px;}");
        html.append(".detail-value{font-size:16px;color:#2c3e50;margin-top:5px;}");
        html.append(".allocations-table{width:100%;border-collapse:collapse;margin:20px 0;}");
        html.append(".allocations-table th,.allocations-table td{border:1px solid #ddd;padding:12px;text-align:left;}");
        html.append(".allocations-table th{background:#34495e;color:white;}");
        html.append(".allocations-table tr:nth-child(even){background:#f2f2f2;}");
        html.append(".total-row{font-weight:bold;background:#e8f5e9;}");
        html.append(".footer{text-align:center;margin-top:40px;padding-top:20px;border-top:1px solid #ddd;color:#7f8c8d;font-size:12px;}");
        html.append(".signature{margin-top:50px;display:flex;justify-content:space-between;}");
        html.append(".sig-line{border-top:1px solid #333;width:200px;padding-top:5px;text-align:center;font-size:12px;}");
        html.append("</style></head><body>");
        
        html.append("<div class='header'>");
        html.append("<div class='school-name'>SCHOOL BACK OFFICE</div>");
        html.append("<div class='receipt-title'>Official Fee Receipt</div>");
        html.append("<div class='receipt-number'>Receipt No: ").append(receipt.getReceiptNumber()).append("</div>");
        html.append("</div>");
        
        html.append("<div class='details'>");
        html.append("<div class='detail-group'>");
        html.append("<div class='detail-label'>Student Name</div>");
        html.append("<div class='detail-value'>").append(student.getFirstName()).append(" ").append(student.getLastName()).append("</div>");
        html.append("</div>");
        html.append("<div class='detail-group'>");
        html.append("<div class='detail-label'>Student ID</div>");
        html.append("<div class='detail-value'>").append(student.getId()).append("</div>");
        html.append("</div>");
        html.append("<div class='detail-group'>");
        html.append("<div class='detail-label'>Invoice Number</div>");
        html.append("<div class='detail-value'>").append(payment.getInvoice().getInvoiceNumber()).append("</div>");
        html.append("</div>");
        html.append("<div class='detail-group'>");
        html.append("<div class='detail-label'>Payment Date</div>");
        html.append("<div class='detail-value'>").append(payment.getPaymentDate()).append("</div>");
        html.append("</div>");
        html.append("<div class='detail-group'>");
        html.append("<div class='detail-label'>Payment Mode</div>");
        html.append("<div class='detail-value'>").append(payment.getPaymentMode()).append("</div>");
        html.append("</div>");
        if (payment.getTransactionReference() != null) {
            html.append("<div class='detail-group'>");
            html.append("<div class='detail-label'>Transaction Ref</div>");
            html.append("<div class='detail-value'>").append(payment.getTransactionReference()).append("</div>");
            html.append("</div>");
        }
        html.append("</div>");
        
        html.append("<table class='allocations-table'>");
        html.append("<thead><tr><th>Fee Component</th><th style='text-align:right;'>Amount</th></tr></thead>");
        html.append("<tbody>");
        
        BigDecimal total = BigDecimal.ZERO;
        for (FeePaymentAllocation alloc : payment.getAllocations()) {
            html.append("<tr>");
            html.append("<td>").append(alloc.getInvoiceItem().getComponentName()).append("</td>");
            html.append("<td style='text-align:right;'>").append(alloc.getAllocatedAmount()).append("</td>");
            html.append("</tr>");
            total = total.add(alloc.getAllocatedAmount());
        }
        
        html.append("<tr class='total-row'>");
        html.append("<td>Total</td>");
        html.append("<td style='text-align:right;'>").append(total).append("</td>");
        html.append("</tr>");
        
        html.append("</tbody></table>");
        
        html.append("<div class='signature'>");
        html.append("<div class='sig-line'>Authorized Signatory</div>");
        html.append("<div class='sig-line'>Date: ").append(LocalDateTime.now().toLocalDate()).append("</div>");
        html.append("</div>");
        
        html.append("<div class='footer'>");
        html.append("This is a computer-generated receipt. No signature required.<br/>");
        html.append("Generated on: ").append(LocalDateTime.now()).append("<br/>");
        html.append("School Back Office Management System");
        html.append("</div>");
        
        html.append("</body></html>");
        return html.toString();
    }

    // Inner class to create MultipartFile from byte array
    private static class ByteArrayMultipartFile implements MultipartFile {
        private final byte[] content;
        private final String filename;

        public ByteArrayMultipartFile(byte[] content, String filename) {
            this.content = content;
            this.filename = filename;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return filename;
        }

        @Override
        public String getContentType() {
            return "application/pdf";
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() throws IOException {
            return content;
        }

        @Override
        public java.io.InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
            java.nio.file.Files.write(dest.toPath(), content);
        }
    }
}
