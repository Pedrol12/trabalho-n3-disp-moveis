package org.example.repository.highway;

import org.example.domain.highway.HighwayCargoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HighwayCargoRepository extends JpaRepository<HighwayCargoEntity, String> {
}

