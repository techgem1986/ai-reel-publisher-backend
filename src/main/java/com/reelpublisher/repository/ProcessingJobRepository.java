package com.reelpublisher.repository;

import com.reelpublisher.entity.ProcessingJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProcessingJobRepository extends JpaRepository<ProcessingJob, UUID> {
    List<ProcessingJob> findByReelIdOrderByCreatedAtAsc(UUID reelId);
    List<ProcessingJob> findByStatus(String status);
    long countByStatus(String status);
}