package org.example.repository.rail;

import org.example.domain.rail.RailTerminalBranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RailTerminalBranchRepository extends JpaRepository<RailTerminalBranchEntity, String> {
    List<RailTerminalBranchEntity> findAllByOrderByLoopAnglePositionAsc();
}

