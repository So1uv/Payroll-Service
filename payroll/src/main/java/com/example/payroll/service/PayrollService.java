package com.example.payroll.service;

import com.example.payroll.dto.PayrollDto;
import com.example.payroll.entity.Employee;
import com.example.payroll.entity.Payroll;
import com.example.payroll.entity.TaxRate;
import com.example.payroll.repository.PayrollRepository;
import com.example.payroll.repository.TaxRateRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final TaxRateRepository taxRateRepository;
    private final BonusService bonusService;
    private final AuditService auditService;

    public PayrollService(PayrollRepository payrollRepository,
                          TaxRateRepository taxRateRepository,
                          BonusService bonusService,
                          AuditService auditService) {
        this.payrollRepository = payrollRepository;
        this.taxRateRepository = taxRateRepository;
        this.bonusService = bonusService;
        this.auditService = auditService;
    }

    @Transactional
    public Payroll calculateSalary(Employee employee) {
        double gross = employee.getBaseSalary();

        double bonusAmount = bonusService.getTotalBonusForEmployee(employee.getId());

        double totalGross = gross + bonusAmount;

        List<TaxRate> taxes = taxRateRepository.findAll();
        double totalTax = 0.0;
        for (TaxRate tax : taxes) {
            totalTax += totalGross * tax.getRate();
        }

        double net = totalGross - totalTax;

        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setGrossSalary(gross);
        payroll.setBonusAmount(bonusAmount);
        payroll.setTaxAmount(totalTax);
        payroll.setNetSalary(net);
        payroll.setPaymentDate(LocalDate.now());

        Payroll saved = payrollRepository.save(payroll);

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        auditService.log("CALCULATE_SALARY for employee id=" + employee.getId(), username);

        return saved;
    }

    public List<PayrollDto> getAllPayrollDtos() {
        return payrollRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public List<PayrollDto> getPayrollByEmployee(Long employeeId) {
        return payrollRepository.findAllByEmployeeId(employeeId).stream()
                .map(this::toDto)
                .toList();
    }

    public PayrollDto toDto(Payroll p) {
        PayrollDto dto = new PayrollDto();
        dto.setId(p.getId());
        dto.setEmployeeName(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName());
        dto.setGrossSalary(p.getGrossSalary());
        dto.setBonusAmount(p.getBonusAmount());
        dto.setTaxAmount(p.getTaxAmount());
        dto.setNetSalary(p.getNetSalary());
        dto.setPaymentDate(p.getPaymentDate());
        return dto;
    }
}
