package com.finance.config;

import com.finance.dto.UserRegistrationDTO;
import com.finance.model.Role;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.model.User;
import com.finance.repository.TransactionRepository;
import com.finance.repository.UserRepository;
import com.finance.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        log.info("=== Seeding initial data ===");
        try {
            User admin   = createUser("admin",   "admin123",   "admin@finance.com",   Role.ADMIN);
            User analyst = createUser("analyst", "analyst123", "analyst@finance.com", Role.ANALYST);
            User viewer  = createUser("viewer",  "viewer123",  "viewer@finance.com",  Role.VIEWER);
            seedTransactions(admin, analyst);
            log.info("=== Seeding complete ===");
        } catch (Exception e) {
            log.error("=== Seeding FAILED ===", e);
        }
    }

    private User createUser(String username, String password, String email, Role role) {
        try {
            UserRegistrationDTO dto = new UserRegistrationDTO();
            dto.setUsername(username);
            dto.setPassword(password);
            dto.setEmail(email);
            dto.setRole(role);
            User u = userService.create(dto);
            log.info("  Created: {} | role={} | active={} | passwordHash={}",
                     u.getUsername(), u.getRole(), u.isActive(),
                     u.getPassword().substring(0, 10) + "...");
            return u;
        } catch (Exception e) {
            log.error("  FAILED to create user: {}", username, e);
            throw e;
        }
    }

    private void seedTransactions(User admin, User analyst) {
        Object[][] data = {
            { new BigDecimal("5000.00"), TransactionType.INCOME,  "Salary",     LocalDate.now().minusDays(5),  "Monthly salary",       admin },
            { new BigDecimal("1200.00"), TransactionType.EXPENSE, "Rent",       LocalDate.now().minusDays(4),  "Office rent",          admin },
            { new BigDecimal("800.00"),  TransactionType.INCOME,  "Freelance",  LocalDate.now().minusDays(10), "Client project",       analyst },
            { new BigDecimal("250.00"),  TransactionType.EXPENSE, "Utilities",  LocalDate.now().minusDays(3),  "Electricity bill",     admin },
            { new BigDecimal("3500.00"), TransactionType.INCOME,  "Salary",     LocalDate.now().minusMonths(1),"Last month salary",    admin },
            { new BigDecimal("450.00"),  TransactionType.EXPENSE, "Groceries",  LocalDate.now().minusDays(2),  "Weekly groceries",     analyst },
            { new BigDecimal("1500.00"), TransactionType.INCOME,  "Investment", LocalDate.now().minusDays(15), "Dividend income",      admin },
            { new BigDecimal("300.00"),  TransactionType.EXPENSE, "Travel",     LocalDate.now().minusDays(7),  "Business travel",      analyst },
        };

        for (Object[] row : data) {
            Transaction t = Transaction.builder()
                .amount((BigDecimal) row[0])
                .type((TransactionType) row[1])
                .category((String) row[2])
                .date((LocalDate) row[3])
                .description((String) row[4])
                .createdBy((User) row[5])
                .deleted(false)
                .build();
            transactionRepository.save(t);
        }
    }
}