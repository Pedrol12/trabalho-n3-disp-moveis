package org.example.repository.port;

import org.example.domain.port.PortCargoCatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PortCargoCatalogRepository extends JpaRepository<PortCargoCatalogEntity, String> {
}

