package com.example.sgsatm.service;

import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, MessageSource messageSource) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    @Transactional
    public void changePin(User user, String currentPin, String newPin, String confirmPin) {
        if (!passwordEncoder.matches(currentPin, user.getEncryptedPin())) {
            throw new IllegalArgumentException(msg("pin.error.current"));
        }
        if (!newPin.equals(confirmPin)) {
            throw new IllegalArgumentException(msg("pin.error.mismatch"));
        }
        if (newPin.equals(currentPin)) {
            throw new IllegalArgumentException(msg("pin.error.same"));
        }
        user.setEncryptedPin(passwordEncoder.encode(newPin));
        userRepository.save(user);
    }
    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

}
