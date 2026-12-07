package org.example.repository.port;

import org.example.domain.port.ShipScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipScheduleRepository extends JpaRepository<ShipScheduleEntity, Long> {
    List<ShipScheduleEntity> findByBerth_IdOrderByStartDayAsc(String berthId);
    List<ShipScheduleEntity> findByShipNameIgnoreCase(String shipName);
}

