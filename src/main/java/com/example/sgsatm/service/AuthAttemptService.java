package com.example.sgsatm.service;

import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthAttemptService {
    private final UserRepository userRepository;
    private final SecurityLogService securityLogService;
    private final MessageSource messageSource;

    public AuthAttemptService(UserRepository userRepository, SecurityLogService securityLogService, MessageSource messageSource) {
        this.userRepository = userRepository;
        this.securityLogService = securityLogService;
        this.messageSource = messageSource;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public FailedAttemptResult registerFailedAttempt(Long userId, String loginMethod, HttpServletRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(msg("admin.error.userNotFound")));

        int failedAttempts = user.getFailedAttempts() == null ? 0 : user.getFailedAttempts();
        failedAttempts++;
        user.setFailedAttempts(failedAttempts);

        boolean blocked = failedAttempts >= 3;
        if (blocked) {
            user.setBlocked(true);
            securityLogService.log(
                    "ACCOUNT_BLOCKED",
                    msg("login.log.blockedByAttempts", loginMethod),
                    "FAILED",
                    user,
                    request
            );
        }

        userRepository.saveAndFlush(user);
        securityLogService.log(
                "LOGIN",
                msg("login.log.pinIncorrect", loginMethod, failedAttempts),
                "FAILED",
                user,
                request
        );

        return new FailedAttemptResult(Math.max(0, 3 - failedAttempts), blocked);
    }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }

    public record FailedAttemptResult(int remainingAttempts, boolean blocked) {}
}
