package com.example.microservices_ss11_ls01.controller;

import com.example.microservices_ss11_ls01.entity.Medicine;
import com.example.microservices_ss11_ls01.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping
    public ResponseEntity<Medicine> create(@RequestBody Medicine medicine) {
        return ResponseEntity.ok(medicineService.createMedicine(medicine));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getById(@PathVariable Long id) {
        return ResponseEntity.ok(medicineService.getMedicineById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> update(@PathVariable Long id, @RequestBody Medicine medicine) {
        medicine.setId(id);
        return ResponseEntity.ok(medicineService.updateMedicine(medicine));
    }

    @PutMapping("/sell/{id}")
    public void sellMedicine(@PathVariable Long id) {
        Thread thread1 = new Thread(() -> {
            String rsBuy = medicineService.sellMedicine(id);
            System.out.println("Người dùng 1 : " + rsBuy);
        });

        Thread thread2 = new Thread(() -> {
            String rsBuy = medicineService.sellMedicine(id);
            System.out.println("Người dùng 2 : " + rsBuy);
        });

        thread2.start();
        thread1.start();
    }
}