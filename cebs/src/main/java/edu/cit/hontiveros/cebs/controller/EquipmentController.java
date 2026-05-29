package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.ResponseDTO;
import edu.cit.hontiveros.cebs.model.Equipment;
import edu.cit.hontiveros.cebs.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping
    public ResponseEntity<ResponseDTO<List<Equipment>>> getAll() {
        return ResponseEntity.ok(ResponseDTO.ok(equipmentService.getAll()));
    }

    @GetMapping("/available")
    public ResponseEntity<ResponseDTO<List<Equipment>>> getAvailable() {
        return ResponseEntity.ok(ResponseDTO.ok(equipmentService.getAvailable()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDTO<Equipment>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseDTO.ok(equipmentService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ResponseDTO<Equipment>> create(@RequestBody Equipment equipment) {
        return ResponseEntity.ok(ResponseDTO.ok(equipmentService.create(equipment)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDTO<Equipment>> update(@PathVariable Long id, @RequestBody Equipment equipment) {
        return ResponseEntity.ok(ResponseDTO.ok(equipmentService.update(id, equipment)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDTO<Void>> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return ResponseEntity.ok(ResponseDTO.ok("Deleted successfully", null));
    }
}
