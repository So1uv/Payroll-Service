package com.example.payroll.config;

import com.example.payroll.entity.*;
import com.example.payroll.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(UserRepository userRepository,
                           RoleRepository roleRepository,
                           TaxRateRepository taxRateRepository,
                           EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder) {
        return args -> {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);

            Role accountantRole = new Role();
            accountantRole.setName("ROLE_ACCOUNTANT");
            roleRepository.save(accountantRole);

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);

            User accountant = new User();
            accountant.setUsername("accountant");
            accountant.setPassword(passwordEncoder.encode("password"));
            accountant.setRoles(Set.of(accountantRole));
            userRepository.save(accountant);

            TaxRate incomeTax = new TaxRate();
            incomeTax.setType("INCOME_TAX");
            incomeTax.setRate(0.18);
            taxRateRepository.save(incomeTax);

            TaxRate militaryTax = new TaxRate();
            militaryTax.setType("MILITARY_TAX");
            militaryTax.setRate(0.015);
            taxRateRepository.save(militaryTax);

            Employee emp1 = new Employee();
            emp1.setFirstName("Іван");
            emp1.setLastName("Петренко");
            emp1.setBaseSalary(30000.0);
            emp1.setPosition("Developer");
            employeeRepository.save(emp1);

            Employee emp2 = new Employee();
            emp2.setFirstName("Олена");
            emp2.setLastName("Коваленко");
            emp2.setBaseSalary(25000.0);
            emp2.setPosition("Manager");
            employeeRepository.save(emp2);
        };
    }
}
