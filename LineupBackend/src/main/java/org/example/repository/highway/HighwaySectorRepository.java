package org.example.repository.highway;

import org.example.domain.highway.HighwaySectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HighwaySectorRepository extends JpaRepository<HighwaySectorEntity, String> {
}

