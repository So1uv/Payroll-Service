package com.example.payroll.repository;

import com.example.payroll.entity.Bonus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BonusRepository extends JpaRepository<Bonus, Long> {
    List<Bonus> findAllByEmployeeId(Long employeeId);
}
