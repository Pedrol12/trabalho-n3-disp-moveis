package org.example.repository.highway;

import org.example.domain.highway.TruckScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TruckScheduleRepository extends JpaRepository<TruckScheduleEntity, String> {
    List<TruckScheduleEntity> findByHighwayLine_LineNumberOrderByStartSlotAsc(Integer lineNumber);

    @Query("SELECT t FROM TruckScheduleEntity t WHERE LOWER(t.plateAndFleet) = LOWER(:plateAndFleet)")
    List<TruckScheduleEntity> findByPlateAndFleetIgnoreCase(@Param("plateAndFleet") String plateAndFleet);
}
