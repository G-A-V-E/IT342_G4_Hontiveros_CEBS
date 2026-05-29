package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.model.Equipment;
import java.util.List;

public interface EquipmentService {
    List<Equipment> getAll();
    List<Equipment> getAvailable();
    Equipment getById(Long id);
    Equipment create(Equipment equipment);
    Equipment update(Long id, Equipment equipment);
    void delete(Long id);
}