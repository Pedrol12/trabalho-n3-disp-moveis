package org.example.repository.rail;

import org.example.domain.rail.TrainCompositionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrainCompositionRepository extends JpaRepository<TrainCompositionEntity, Long> {
    List<TrainCompositionEntity> findByScheduledDateOrderByArrivalHourAsc(LocalDate scheduledDate);
}

