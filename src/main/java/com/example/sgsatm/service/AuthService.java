package com.example.sgsatm.service;

import com.example.sgsatm.entity.Card;
import com.example.sgsatm.entity.CardStatus;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.CardRepository;
import com.example.sgsatm.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityLogService securityLogService;
    private final SessionService sessionService;
    private final AuthAttemptService authAttemptService;
    private final MessageSource messageSource;

    public AuthService(UserRepository userRepository,
                       CardRepository cardRepository,
                       PasswordEncoder passwordEncoder,
                       SecurityLogService securityLogService,
                       SessionService sessionService,
                       AuthAttemptService authAttemptService,
                       MessageSource messageSource) {
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityLogService = securityLogService;
        this.sessionService = sessionService;
        this.authAttemptService = authAttemptService;
        this.messageSource = messageSource;
    }

    @Transactional(noRollbackFor = {IllegalArgumentException.class, IllegalStateException.class})
    public User authenticate(String identifier, String pin, HttpServletRequest request) {
        LoginResolution resolution = resolveUser(identifier)
                .orElseThrow(() -> new IllegalArgumentException(msg("login.error.notFound")));
        User user = resolution.user();

        if (Boolean.TRUE.equals(user.getBlocked())) {
            securityLogService.log("LOGIN", msg("login.log.blockedAttempt", resolution.method()), "FAILED", user, request);
            throw new IllegalStateException(msg("login.error.blocked"));
        }

        if (!passwordEncoder.matches(pin, user.getEncryptedPin())) {
            AuthAttemptService.FailedAttemptResult attemptResult =
                    authAttemptService.registerFailedAttempt(user.getId(), resolution.method(), request);

            if (attemptResult.blocked()) {
                throw new IllegalArgumentException(msg("login.error.nowBlocked"));
            }

            int remaining = attemptResult.remainingAttempts();
            throw new IllegalArgumentException(remaining == 1
                    ? msg("login.error.remaining.one")
                    : msg("login.error.remaining.many", remaining));
        }

        user.setFailedAttempts(0);
        user.setLastLogin(LocalDateTime.now());
        userRepository.saveAndFlush(user);
        securityLogService.log("LOGIN", msg("login.log.success", resolution.method()), "SUCCESS", user, request);
        return user;
    }

    @Transactional
    public void unlockUser(Long userId, User admin, HttpServletRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(msg("admin.error.userNotFound")));
        user.setBlocked(false);
        user.setFailedAttempts(0);
        userRepository.save(user);
        securityLogService.log("ACCOUNT_UNLOCKED", msg("login.log.unlocked", user.getCi()), "SUCCESS", admin, request);
    }

    public Long registerSession(User user) {
        return sessionService.open(user).getId();
    }

    public void closeSession(Long sessionId) {
        sessionService.close(sessionId);
    }

    private Optional<LoginResolution> resolveUser(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) return Optional.empty();
        String cleanIdentifier = identifier.trim();
        Optional<User> byCi = userRepository.findByCi(cleanIdentifier);
        if (byCi.isPresent()) return Optional.of(new LoginResolution(byCi.get(), "C.I."));
        Optional<Card> byCard = cardRepository.findByCardNumber(cleanIdentifier);
        if (byCard.isPresent()) {
            Card card = byCard.get();
            if (card.getStatus() != CardStatus.ACTIVE || card.getExpirationDate().isBefore(LocalDate.now())) {
                throw new IllegalStateException(msg("login.error.cardInvalid"));
            }
            return Optional.of(new LoginResolution(card.getAccount().getUser(), msg("login.method.card")));
        }
        return Optional.empty();
    }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    private record LoginResolution(User user, String method) {}
}
