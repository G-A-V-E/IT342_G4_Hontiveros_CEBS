package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.dto.EquipmentRequest;
import edu.cit.hontiveros.cebs.dto.EquipmentResponse;
import edu.cit.hontiveros.cebs.dto.PageResponse;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.Equipment;
import edu.cit.hontiveros.cebs.repository.EquipmentRepository;
import edu.cit.hontiveros.cebs.security.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EquipmentServiceImpl {
    private final EquipmentRepository equipmentRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PageResponse<EquipmentResponse> list(String search, Pageable pageable) {
        Page<Equipment> page = (search != null && !search.isBlank())
                ? equipmentRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(search, search, pageable)
                : equipmentRepository.findAll(pageable);

        return PageResponse.of(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public EquipmentResponse getById(Long id) {
        return toResponse(findEquipment(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public EquipmentResponse create(EquipmentRequest request, Authentication authentication) {
        Equipment saved = equipmentRepository.save(Equipment.builder()
                .name(request.name())
                .description(request.description())
                .quantityAvailable(request.quantityAvailable())
                .status(request.status())
                .category(request.category())
                .imageUrl(request.imageUrl())
                .build());

        auditLogService.log(authentication, "CREATE", "Equipment", String.valueOf(saved.getId()), "SUCCESS", "Created equipment");
        return toResponse(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public EquipmentResponse update(Long id, EquipmentRequest request, Authentication authentication) {
        Equipment equipment = findEquipment(id);
        equipment.setName(request.name());
        equipment.setDescription(request.description());
        equipment.setQuantityAvailable(request.quantityAvailable());
        equipment.setStatus(request.status());
        equipment.setCategory(request.category());
        equipment.setImageUrl(request.imageUrl());

        Equipment saved = equipmentRepository.save(equipment);
        auditLogService.log(authentication, "UPDATE", "Equipment", String.valueOf(saved.getId()), "SUCCESS", "Updated equipment");
        return toResponse(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id, Authentication authentication) {
        Equipment equipment = findEquipment(id);
        equipmentRepository.delete(equipment);
        auditLogService.log(authentication, "DELETE", "Equipment", String.valueOf(id), "SUCCESS", "Deleted equipment");
    }

    private Equipment findEquipment(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));
    }

    private EquipmentResponse toResponse(Equipment equipment) {
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getName(),
                equipment.getDescription(),
                equipment.getQuantityAvailable(),
                equipment.getStatus(),
                equipment.getCategory(),
                equipment.getImageUrl()
        );
    }
}