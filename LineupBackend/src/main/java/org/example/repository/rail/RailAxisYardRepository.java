package org.example.repository.rail;

import org.example.domain.rail.RailAxisYardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RailAxisYardRepository extends JpaRepository<RailAxisYardEntity, String> {
}

