package com.example.sgsatm.service;

import com.example.sgsatm.dto.RegisterForm;
import com.example.sgsatm.entity.*;
import com.example.sgsatm.repository.AccountRepository;
import com.example.sgsatm.repository.CardRepository;
import com.example.sgsatm.repository.RoleRepository;
import com.example.sgsatm.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.UUID;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityLogService securityLogService;
    private final MessageSource messageSource;

    @Value("${atm.upload.dir:uploads/documents}")
    private String uploadDir;

    public RegistrationService(UserRepository userRepository, RoleRepository roleRepository,
                               AccountRepository accountRepository, CardRepository cardRepository,
                               PasswordEncoder passwordEncoder, SecurityLogService securityLogService,
                               MessageSource messageSource) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.accountRepository = accountRepository;
        this.cardRepository = cardRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityLogService = securityLogService;
        this.messageSource = messageSource;
    }

    @Transactional
    public User register(RegisterForm form, HttpServletRequest request) {
        if (userRepository.findByCi(form.getCi()).isPresent()) {
            throw new IllegalArgumentException(msg("register.error.ciExists"));
        }
        if (cardRepository.findByCardNumber(form.getCardNumber()).isPresent()) {
            throw new IllegalArgumentException(msg("register.error.cardExists"));
        }
        validateImage(form.getDocumentFront(), msg("register.document.front"));
        validateImage(form.getDocumentBack(), msg("register.document.back"));

        String[] names = splitFullName(form.getFullName());
        User user = new User();
        user.setFirstName(names[0]);
        user.setLastName(names[1]);
        user.setCi(form.getCi());
        user.setEmail(form.getEmail());
        user.setPhoneNumber(form.getPhoneNumber());
        user.setEncryptedPin(passwordEncoder.encode(form.getPin()));
        user.setDocumentFrontPath(storeFile(form.getDocumentFront(), form.getCi(), "anverso"));
        user.setDocumentBackPath(storeFile(form.getDocumentBack(), form.getCi(), "reverso"));
        user.setRoles(new LinkedHashSet<>());
        roleRepository.findByRoleName("CLIENT").ifPresent(role -> user.getRoles().add(role));
        User savedUser = userRepository.save(user);

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus(AccountStatus.ACTIVE);
        account.setDailyLimit(new BigDecimal("1000.00"));
        account.setUser(savedUser);
        Account savedAccount = accountRepository.save(account);

        Card card = new Card();
        card.setCardNumber(form.getCardNumber());
        card.setExpirationDate(LocalDate.now().plusYears(4));
        card.setStatus(CardStatus.ACTIVE);
        card.setAccount(savedAccount);
        cardRepository.save(card);

        securityLogService.log("REGISTER", "Cliente registrado con cuenta " + savedAccount.getAccountNumber(), "SUCCESS", savedUser, request);
        return savedUser;
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = "10" + String.valueOf(System.currentTimeMillis()).substring(5) + (int) (Math.random() * 90 + 10);
        } while (accountRepository.findByAccountNumber(number).isPresent());
        return number;
    }

    private String[] splitFullName(String fullName) {
        String cleaned = fullName.trim().replaceAll("\\s+", " ");
        int pos = cleaned.indexOf(' ');
        if (pos < 0) return new String[]{cleaned, "Cliente"};
        return new String[]{cleaned.substring(0, pos), cleaned.substring(pos + 1)};
    }

    private void validateImage(MultipartFile file, String label) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(msg("register.error.uploadDocument", label));
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(msg("register.error.imageOnly", label));
        }
    }

    private String storeFile(MultipartFile file, String ci, String side) {
        try {
            Path dir = Path.of(uploadDir);
            Files.createDirectories(dir);
            String original = file.getOriginalFilename() == null ? "document.jpg" : file.getOriginalFilename();
            String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".jpg";
            String filename = ci + "_" + side + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
            Path target = dir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException e) {
            throw new IllegalStateException(msg("register.error.saveDocument"));
        }
    }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }
}
