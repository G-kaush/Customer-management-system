package com.example.cms.service;

import com.example.cms.dto.BulkImportStartResponse;
import com.example.cms.dto.BulkImportStatusResponse;
import com.example.cms.entity.BulkImportJob;
import com.example.cms.entity.BulkImportStatus;
import com.example.cms.exception.BadRequestException;
import com.example.cms.exception.NotFoundException;
import com.example.cms.repository.BulkImportJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BulkImportService {

    private final BulkImportJobRepository bulkImportJobRepository;
    private final BulkImportAsyncService bulkImportAsyncService;

    public BulkImportService(BulkImportJobRepository bulkImportJobRepository,
                             BulkImportAsyncService bulkImportAsyncService) {
        this.bulkImportJobRepository = bulkImportJobRepository;
        this.bulkImportAsyncService = bulkImportAsyncService;
    }

    public BulkImportStartResponse startImport(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please upload a non-empty Excel file");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".xlsx")) {
            throw new BadRequestException("Only .xlsx files are supported");
        }

        String jobId = UUID.randomUUID().toString();
        BulkImportJob job = new BulkImportJob();
        job.setId(jobId);
        job.setStatus(BulkImportStatus.PENDING);
        job.setTotalRecords(0);
        job.setCreatedRecords(0);
        job.setUpdatedRecords(0);
        job.setFailedRecords(0);
        job.setCreatedAt(LocalDateTime.now());
        bulkImportJobRepository.save(job);

        Path tempFile;
        try {
            tempFile = Files.createTempFile("customer-import-" + jobId, ".xlsx");
            file.transferTo(tempFile.toFile());
        } catch (IOException ex) {
            throw new BadRequestException("Unable to process uploaded file: " + ex.getMessage());
        }

        bulkImportAsyncService.process(jobId, tempFile);
        return new BulkImportStartResponse(jobId, BulkImportStatus.PENDING);
    }

    public BulkImportStatusResponse getStatus(String jobId) {
        BulkImportJob job = bulkImportJobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Bulk import job not found: " + jobId));

        BulkImportStatusResponse response = new BulkImportStatusResponse();
        response.setId(job.getId());
        response.setStatus(job.getStatus());
        response.setTotalRecords(job.getTotalRecords());
        response.setCreatedRecords(job.getCreatedRecords());
        response.setUpdatedRecords(job.getUpdatedRecords());
        response.setFailedRecords(job.getFailedRecords());
        response.setErrorMessage(job.getErrorMessage());
        response.setCreatedAt(job.getCreatedAt());
        response.setCompletedAt(job.getCompletedAt());
        return response;
    }
}
