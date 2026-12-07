package org.example.repository.port;

import org.example.domain.port.TideMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TideMeasurementRepository extends JpaRepository<TideMeasurementEntity, Long> {
    List<TideMeasurementEntity> findByTideTable_IdAndDayNumberOrderByFractionalDayAsc(Long tideTableId, int dayNumber);
}

