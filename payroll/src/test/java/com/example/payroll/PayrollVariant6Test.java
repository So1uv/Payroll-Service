package com.example.payroll;

import com.example.payroll.dto.BonusRequest;
import com.example.payroll.dto.PayrollDto;
import com.example.payroll.entity.*;
import com.example.payroll.repository.*;
import com.example.payroll.service.BonusService;
import com.example.payroll.service.PayrollService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PayrollVariant6Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private BonusRepository bonusRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private TaxRateRepository taxRateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private BonusService bonusService;

    @Autowired
    private PayrollService payrollService;

    @Autowired
    private ObjectMapper objectMapper;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        payrollRepository.deleteAll();
        bonusRepository.deleteAll();
        employeeRepository.deleteAll();
        taxRateRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        TaxRate tax = new TaxRate();
        tax.setType("INCOME_TAX");
        tax.setRate(0.18);
        taxRateRepository.save(tax);

        testEmployee = new Employee();
        testEmployee.setFirstName("Тест");
        testEmployee.setLastName("Працівник");
        testEmployee.setBaseSalary(10000.0);
        testEmployee.setPosition("Developer");
        testEmployee = employeeRepository.save(testEmployee);

        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        roleRepository.save(adminRole);

        Role accountantRole = new Role();
        accountantRole.setName("ROLE_ACCOUNTANT");
        roleRepository.save(accountantRole);

        User accountant = new User();
        accountant.setUsername("accountant");
        accountant.setPassword(passwordEncoder.encode("password"));
        accountant.setRoles(Set.of(accountantRole));
        userRepository.save(accountant);
    }

    // Тест 1: бонус коректно додається до gross salary при розрахунку
    @Test
    @WithMockUser(username = "accountant", roles = {"ACCOUNTANT"})
    void test1_bonusIsAddedToGrossSalary() {
        Bonus bonus = new Bonus();
        bonus.setEmployee(testEmployee);
        bonus.setAmount(2000.0);
        bonus.setReason("Performance");
        bonusRepository.save(bonus);

        Payroll result = payrollService.calculateSalary(testEmployee);

        assertEquals(10000.0, result.getGrossSalary());
        assertEquals(2000.0, result.getBonusAmount());

        double expectedTotalGross = 12000.0;
        double expectedTax = expectedTotalGross * 0.18;
        double expectedNet = expectedTotalGross - expectedTax;

        assertEquals(expectedTax, result.getTaxAmount(), 0.01);
        assertEquals(expectedNet, result.getNetSalary(), 0.01);
    }

    // Тест 2: відсутність бонусу не впливає на базову зарплату
    @Test
    @WithMockUser(username = "accountant", roles = {"ACCOUNTANT"})
    void test2_noBonus_doesNotAffectBaseSalary() {
        Payroll result = payrollService.calculateSalary(testEmployee);

        assertEquals(10000.0, result.getGrossSalary());
        assertEquals(0.0, result.getBonusAmount(), 0.01);

        double expectedTax = 10000.0 * 0.18;
        double expectedNet = 10000.0 - expectedTax;

        assertEquals(expectedTax, result.getTaxAmount(), 0.01);
        assertEquals(expectedNet, result.getNetSalary(), 0.01);
    }

    // Тест 3: правильність розрахунку net salary з урахуванням податку та бонусу
    @Test
    @WithMockUser(username = "accountant", roles = {"ACCOUNTANT"})
    void test3_netSalaryCalculationWithBonusAndTax() {
        Bonus bonus = new Bonus();
        bonus.setEmployee(testEmployee);
        bonus.setAmount(5000.0);
        bonus.setReason("Annual bonus");
        bonusRepository.save(bonus);

        Payroll result = payrollService.calculateSalary(testEmployee);

        double totalGross = testEmployee.getBaseSalary() + 5000.0;
        double tax = totalGross * 0.18;
        double expectedNet = totalGross - tax;

        assertEquals(expectedNet, result.getNetSalary(), 0.01);
        assertTrue(result.getNetSalary() > 0);
        assertTrue(result.getNetSalary() < totalGross);
    }

    // Тест 4: бонус зберігається у базі даних при створенні запису
    @Test
    @WithMockUser(username = "accountant", roles = {"ACCOUNTANT"})
    void test4_bonusIsSavedToDatabase() {
        BonusRequest request = new BonusRequest();
        request.setEmployeeId(testEmployee.getId());
        request.setAmount(3000.0);
        request.setReason("Holiday bonus");

        Bonus savedBonus = bonusService.createBonus(request);

        assertNotNull(savedBonus.getId());
        Bonus fromDb = bonusRepository.findById(savedBonus.getId()).orElseThrow();
        assertEquals(3000.0, fromDb.getAmount(), 0.01);
        assertEquals("Holiday bonus", fromDb.getReason());
        assertEquals(testEmployee.getId(), fromDb.getEmployee().getId());
    }

    // Тест 5: доступ до функціоналу лише для ролі ACCOUNTANT або ADMIN
    @Test
    void test5_accessDeniedForUnauthenticatedUser() throws Exception {
        mockMvc.perform(post("/api/payroll/calculate/" + testEmployee.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "accountant", roles = {"ACCOUNTANT"})
    void test5b_accountantCanAccessPayroll() throws Exception {
        mockMvc.perform(post("/api/payroll/calculate/" + testEmployee.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "accountant", roles = {"ACCOUNTANT"})
    void test5c_accountantCanCreateBonus() throws Exception {
        BonusRequest request = new BonusRequest();
        request.setEmployeeId(testEmployee.getId());
        request.setAmount(1000.0);
        request.setReason("Test");

        mockMvc.perform(post("/api/bonus")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
