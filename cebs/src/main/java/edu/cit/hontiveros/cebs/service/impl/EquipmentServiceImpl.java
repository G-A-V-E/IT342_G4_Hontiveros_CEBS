package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.exception.BadRequestException;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.Category;
import edu.cit.hontiveros.cebs.model.Equipment;
import edu.cit.hontiveros.cebs.repository.CategoryRepository;
import edu.cit.hontiveros.cebs.repository.EquipmentRepository;
import edu.cit.hontiveros.cebs.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<Equipment> getAll() {
        return equipmentRepository.findAll();
    }

    @Override
    public List<Equipment> getAvailable() {
        return equipmentRepository.findByStatus("available");
    }

    @Override
    public Equipment getById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));
    }

    @Override
    @Transactional
    public Equipment create(Equipment equipment) {
        validateQuantity(equipment.getQuantityAvailable());
        validateCategory(equipment.getCategory());
        updateStatus(equipment);
        return equipmentRepository.save(equipment);
    }

    @Override
    @Transactional
    public Equipment update(Long id, Equipment equipment) {
        Equipment existing = getById(id);
        validateQuantity(equipment.getQuantityAvailable());
        validateCategory(equipment.getCategory());
        
        existing.setName(equipment.getName());
        existing.setDescription(equipment.getDescription());
        existing.setQuantityAvailable(equipment.getQuantityAvailable());
        existing.setCategory(equipment.getCategory());
        updateStatus(existing);
        return equipmentRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Equipment eq = getById(id);
        equipmentRepository.delete(eq);
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new BadRequestException("Quantity must be 0 or more");
        }
    }

    private void validateCategory(Category category) {
        if (category == null || category.getId() == null) {
            throw new BadRequestException("Category is required");
        }
        if (!categoryRepository.existsById(category.getId())) {
            throw new BadRequestException("Category with id " + category.getId() + " does not exist");
        }
    }

    private void updateStatus(Equipment equipment) {
        equipment.setStatus(equipment.getQuantityAvailable() > 0 ? "available" : "unavailable");
    }
}