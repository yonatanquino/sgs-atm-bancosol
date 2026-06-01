package com.example.sgsatm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

public class RegisterForm {
    @NotBlank(message = "{validation.register.fullName}")
    private String fullName;

    @NotBlank(message = "{validation.register.ci}")
    private String ci;

    @NotBlank(message = "{validation.register.phone}")
    private String phoneNumber;

    @Pattern(regexp = "\\d{4,6}", message = "{validation.register.pin}")
    private String pin;

    @Email(message = "{validation.register.emailInvalid}")
    @NotBlank(message = "{validation.register.emailRequired}")
    private String email;

    @Pattern(regexp = "\\d{13,20}", message = "{validation.register.card}")
    private String cardNumber;

    private MultipartFile documentFront;
    private MultipartFile documentBack;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getCi() { return ci; }
    public void setCi(String ci) { this.ci = ci; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public MultipartFile getDocumentFront() { return documentFront; }
    public void setDocumentFront(MultipartFile documentFront) { this.documentFront = documentFront; }
    public MultipartFile getDocumentBack() { return documentBack; }
    public void setDocumentBack(MultipartFile documentBack) { this.documentBack = documentBack; }
}
