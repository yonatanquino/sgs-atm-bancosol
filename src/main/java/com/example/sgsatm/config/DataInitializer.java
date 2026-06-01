package com.example.sgsatm.config;

import com.example.sgsatm.entity.*;
import com.example.sgsatm.repository.AccountRepository;
import com.example.sgsatm.repository.BanknoteRecordRepository;
import com.example.sgsatm.repository.CardRepository;
import com.example.sgsatm.repository.CashInventoryRepository;
import com.example.sgsatm.repository.RoleRepository;
import com.example.sgsatm.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final BanknoteRecordRepository banknoteRecordRepository;
    private final CashInventoryRepository cashInventoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository,
                           AccountRepository accountRepository, CardRepository cardRepository,
                           BanknoteRecordRepository banknoteRecordRepository,
                           CashInventoryRepository cashInventoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.accountRepository = accountRepository;
        this.cardRepository = cardRepository;
        this.banknoteRecordRepository = banknoteRecordRepository;
        this.cashInventoryRepository = cashInventoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByRoleName("ADMIN").orElseGet(() -> createRole("ADMIN"));
        Role clientRole = roleRepository.findByRoleName("CLIENT").orElseGet(() -> createRole("CLIENT"));
        createAdmin(adminRole);
        createDemoClient(clientRole);
        seedBanknoteRecords();
        seedCashInventory();
    }

    private Role createRole(String name) {
        Role role = new Role();
        role.setRoleName(name);
        return roleRepository.save(role);
    }

    private void createAdmin(Role adminRole) {
        if (userRepository.findByCi("admin").isPresent()) return;
        User admin = new User();
        admin.setFirstName("Administrador");
        admin.setLastName("BancoSol");
        admin.setCi("admin");
        admin.setEmail("admin@sgsatm.com");
        admin.setPhoneNumber("70000000");
        admin.setEncryptedPin(passwordEncoder.encode("1234"));
        admin.setRoles(new LinkedHashSet<>());
        admin.getRoles().add(adminRole);
        userRepository.save(admin);
    }

    private void createDemoClient(Role clientRole) {
        if (userRepository.findByCi("1234567").isPresent()) return;
        User user = new User();
        user.setFirstName("Cliente");
        user.setLastName("Demo BancoSol");
        user.setCi("1234567");
        user.setEmail("demo@sgsatm.com");
        user.setPhoneNumber("71234567");
        user.setEncryptedPin(passwordEncoder.encode("1234"));
        user.setRoles(new LinkedHashSet<>());
        user.getRoles().add(clientRole);
        User savedUser = userRepository.save(user);

        Account account = new Account();
        account.setAccountNumber("1002003001");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("2500.00"));
        account.setStatus(AccountStatus.ACTIVE);
        account.setDailyLimit(new BigDecimal("1000.00"));
        account.setUser(savedUser);
        Account savedAccount = accountRepository.save(account);

        Card card = new Card();
        card.setCardNumber("4000123412341234");
        card.setExpirationDate(LocalDate.now().plusYears(3));
        card.setStatus(CardStatus.ACTIVE);
        card.setAccount(savedAccount);
        cardRepository.save(card);
    }
    private void seedBanknoteRecords() {
        createBanknoteRecord(10, "B", "B10000001", BanknoteStatus.OBSERVADO,
                "Registro simulado de billete siniestrado u observado para pruebas del módulo.");
        createBanknoteRecord(20, "B", "B20000002", BanknoteStatus.OBSERVADO,
                "Registro simulado de billete siniestrado u observado para pruebas del módulo.");
        createBanknoteRecord(50, "B", "B50000003", BanknoteStatus.OBSERVADO,
                "Registro simulado de billete siniestrado u observado para pruebas del módulo.");
        createBanknoteRecord(10, "B", "B10000099", BanknoteStatus.NO_OBSERVADO,
                "Registro simulado de billete Serie B sin coincidencia con listas observadas.");
        createBanknoteRecord(20, "B", "B20000099", BanknoteStatus.CANJE_RECOMENDADO,
                "Registro simulado: billete no observado, pero con canje recomendado para evitar rechazo comercial.");
        createBanknoteRecord(50, "B", "B50000099", BanknoteStatus.CANJE_RECOMENDADO,
                "Registro simulado: Serie B en circulación legal, con canje recomendado por prevención social.");
        createBanknoteRecord(10, "B", "B10000111", BanknoteStatus.OBSERVADO,
                "Registro simulado de rango sensible asociado a billetes observados.");
        createBanknoteRecord(20, "B", "B20000112", BanknoteStatus.OBSERVADO,
                "Registro simulado de rango sensible asociado a billetes observados.");
        createBanknoteRecord(50, "B", "B50000113", BanknoteStatus.OBSERVADO,
                "Registro simulado de rango sensible asociado a billetes observados.");
        createBanknoteRecord(10, "A", "A10000001", BanknoteStatus.NO_OBSERVADO,
                "Registro simulado de billete no observado fuera de la Serie B.");
    }

    private void createBanknoteRecord(Integer denomination, String series, String serialNumber,
                                      BanknoteStatus status, String reason) {
        if (banknoteRecordRepository.existsByDenominationAndSeriesIgnoreCaseAndSerialNumber(denomination, series, serialNumber)) return;
        BanknoteRecord record = new BanknoteRecord();
        record.setDenomination(denomination);
        record.setSeries(series);
        record.setSerialNumber(serialNumber);
        record.setStatus(status);
        record.setReason(reason);
        banknoteRecordRepository.save(record);
    }

    private void seedCashInventory() {
        createCashInventory(200, 15, 5, 10);
        createCashInventory(100, 25, 10, 18);
        createCashInventory(50, 40, 15, 25);
        createCashInventory(20, 80, 30, 45);
        createCashInventory(10, 120, 40, 60);
    }

    private void createCashInventory(Integer denomination, Integer quantity, Integer minimumStock, Integer reorderPoint) {
        if (cashInventoryRepository.existsByDenomination(denomination)) return;
        CashInventory item = new CashInventory();
        item.setDenomination(denomination);
        item.setQuantityAvailable(quantity);
        item.setMinimumStock(minimumStock);
        item.setReorderPoint(reorderPoint);
        cashInventoryRepository.save(item);
    }

}
