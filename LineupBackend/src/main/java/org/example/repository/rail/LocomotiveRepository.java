package org.example.repository.rail;

import org.example.domain.rail.LocomotiveEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocomotiveRepository extends JpaRepository<LocomotiveEntity, String> {
}

