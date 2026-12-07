package org.example.repository.rail;

import org.example.domain.rail.LocomotiveArrivalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocomotiveArrivalRepository extends JpaRepository<LocomotiveArrivalEntity, String> {
    List<LocomotiveArrivalEntity> findAllByOrderByStartTimeAsc();
}

