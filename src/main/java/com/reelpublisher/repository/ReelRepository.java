package com.reelpublisher.repository;

import com.reelpublisher.entity.Reel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReelRepository extends JpaRepository<Reel, UUID> {

    Page<Reel> findByStatus(String status, Pageable pageable);

    Optional<Reel> findByIdAndStatusNot(UUID id, String status);

    long countByStatus(String status);
}