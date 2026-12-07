package org.example.repository.port;

import org.example.domain.port.BerthEntity;
import org.example.domain.port.CargoCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BerthRepository extends JpaRepository<BerthEntity, String> {
    List<BerthEntity> findAllByOrderByDisplayOrderAsc();
    List<BerthEntity> findByCategoryInOrderByDisplayOrderAsc(List<CargoCategory> categories);
}

