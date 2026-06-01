package com.example.sgsatm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangePinForm {
    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String currentPin;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String newPin;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String confirmPin;

    public String getCurrentPin() { return currentPin; }
    public void setCurrentPin(String currentPin) { this.currentPin = currentPin; }
    public String getNewPin() { return newPin; }
    public void setNewPin(String newPin) { this.newPin = newPin; }
    public String getConfirmPin() { return confirmPin; }
    public void setConfirmPin(String confirmPin) { this.confirmPin = confirmPin; }
}
