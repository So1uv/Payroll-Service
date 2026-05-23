package com.example.payroll.controller;

import com.example.payroll.dto.PayrollDto;
import com.example.payroll.entity.Employee;
import com.example.payroll.repository.EmployeeRepository;
import com.example.payroll.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeRepository employeeRepository;

    public PayrollController(PayrollService payrollService,
                             EmployeeRepository employeeRepository) {
        this.payrollService = payrollService;
        this.employeeRepository = employeeRepository;
    }

    @PostMapping("/calculate/{employeeId}")
    public ResponseEntity<PayrollDto> calculate(@PathVariable Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return ResponseEntity.ok(payrollService.toDto(payrollService.calculateSalary(employee)));
    }

    @GetMapping
    public ResponseEntity<List<PayrollDto>> getAll() {
        return ResponseEntity.ok(payrollService.getAllPayrollDtos());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PayrollDto>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getPayrollByEmployee(employeeId));
    }
}
