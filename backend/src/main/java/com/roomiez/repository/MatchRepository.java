package com.roomiez.repository;

import com.roomiez.entity.MatchRecord;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<MatchRecord, Long> {
    java.util.List<MatchRecord> findByFirstIdOrSecondId(Long firstId, Long secondId);
}