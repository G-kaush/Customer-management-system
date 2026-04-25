package com.example.cms.repository;

import com.example.cms.entity.BulkImportJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BulkImportJobRepository extends JpaRepository<BulkImportJob, String> {
}
