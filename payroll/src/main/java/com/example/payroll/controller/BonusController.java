package com.example.payroll.controller;

import com.example.payroll.dto.BonusRequest;
import com.example.payroll.entity.Bonus;
import com.example.payroll.service.BonusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bonus")
public class BonusController {

    private final BonusService bonusService;

    public BonusController(BonusService bonusService) {
        this.bonusService = bonusService;
    }

    @PostMapping
    public ResponseEntity<Bonus> create(@RequestBody BonusRequest request) {
        return ResponseEntity.ok(bonusService.createBonus(request));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Bonus>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(bonusService.getBonusesForEmployee(employeeId));
    }
}
