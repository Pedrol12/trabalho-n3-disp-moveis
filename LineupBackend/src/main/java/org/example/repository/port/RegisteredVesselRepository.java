package org.example.repository.port;

import org.example.domain.port.RegisteredVesselEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegisteredVesselRepository extends JpaRepository<RegisteredVesselEntity, String> {
}

