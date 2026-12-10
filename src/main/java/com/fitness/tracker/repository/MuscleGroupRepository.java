package com.fitness.tracker.repository;

import com.fitness.tracker.entity.MuscleGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MuscleGroupRepository extends JpaRepository<MuscleGroup, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<MuscleGroup> findAllByOrderByNameAsc();
}
