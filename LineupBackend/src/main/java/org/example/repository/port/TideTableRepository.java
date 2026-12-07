package org.example.repository.port;

import org.example.domain.port.TideTableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TideTableRepository extends JpaRepository<TideTableEntity, Long> {
    Optional<TideTableEntity> findByMonthKey(String monthKey);
    Optional<TideTableEntity> findFirstByActiveMonthTrue();
}

