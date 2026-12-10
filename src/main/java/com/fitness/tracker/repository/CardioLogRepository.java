package com.fitness.tracker.repository;

import com.fitness.tracker.entity.CardioLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardioLogRepository extends JpaRepository<CardioLog, Long> {
}
