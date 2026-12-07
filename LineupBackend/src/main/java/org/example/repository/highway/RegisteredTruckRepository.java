package org.example.repository.highway;

import org.example.domain.highway.RegisteredTruckEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegisteredTruckRepository extends JpaRepository<RegisteredTruckEntity, String> {
}

