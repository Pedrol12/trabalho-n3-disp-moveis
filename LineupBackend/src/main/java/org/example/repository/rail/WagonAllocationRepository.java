package org.example.repository.rail;

import org.example.domain.rail.WagonAllocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WagonAllocationRepository extends JpaRepository<WagonAllocationEntity, String> {
    List<WagonAllocationEntity> findByLocomotiveCodeOrderByPositionOrderAsc(String locomotiveCode);
}

