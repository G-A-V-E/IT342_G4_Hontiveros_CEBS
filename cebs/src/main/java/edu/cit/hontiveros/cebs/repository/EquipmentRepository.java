package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByStatus(String status);
}