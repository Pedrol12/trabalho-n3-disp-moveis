package org.example.repository.rail;

import org.example.domain.rail.WagonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WagonRepository extends JpaRepository<WagonEntity, String> {
    List<WagonEntity> findByLocomotive_LocomotiveCode(String locomotiveCode);
}

