package com.example.payroll.service;

import com.example.payroll.dto.BonusRequest;
import com.example.payroll.entity.Bonus;
import com.example.payroll.entity.Employee;
import com.example.payroll.repository.BonusRepository;
import com.example.payroll.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BonusService {

    private final BonusRepository bonusRepository;
    private final EmployeeRepository employeeRepository;

    public BonusService(BonusRepository bonusRepository, EmployeeRepository employeeRepository) {
        this.bonusRepository = bonusRepository;
        this.employeeRepository = employeeRepository;
    }

    public Bonus createBonus(BonusRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Bonus bonus = new Bonus();
        bonus.setEmployee(employee);
        bonus.setAmount(request.getAmount());
        bonus.setReason(request.getReason());

        return bonusRepository.save(bonus);
    }

    public List<Bonus> getBonusesForEmployee(Long employeeId) {
        return bonusRepository.findAllByEmployeeId(employeeId);
    }

    public double getTotalBonusForEmployee(Long employeeId) {
        return bonusRepository.findAllByEmployeeId(employeeId)
                .stream()
                .mapToDouble(Bonus::getAmount)
                .sum();
    }
}
