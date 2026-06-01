package com.example.sgsatm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class LoginForm {
    @NotBlank
    private String identifier;

    @NotBlank
    @Pattern(regexp = "\\d{4}", message = "{validation.login.pin}")
    private String pin;

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
}
