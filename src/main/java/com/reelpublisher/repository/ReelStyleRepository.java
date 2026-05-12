package com.reelpublisher.repository;

import com.reelpublisher.entity.ReelStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReelStyleRepository extends JpaRepository<ReelStyle, UUID> {
    Optional<ReelStyle> findByName(String name);
    List<ReelStyle> findByIsActiveTrue();
}