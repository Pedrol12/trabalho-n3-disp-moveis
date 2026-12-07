package org.example.repository.highway;

import org.example.domain.highway.HighwayLineEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HighwayLineRepository extends JpaRepository<HighwayLineEntity, Integer> {
    List<HighwayLineEntity> findAllByOrderByLineNumberAsc();
    Optional<HighwayLineEntity> findByLineCode(String lineCode);
    List<HighwayLineEntity> findBySectorNameIgnoreCaseOrderByLineNumberAsc(String sectorName);
}

