package com.example.sgsatm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class BanknoteCheckForm {
    @NotNull(message = "{validation.banknote.denomination}")
    private Integer denomination;

    @NotBlank(message = "{validation.banknote.series}")
    @Pattern(regexp = "[A-Za-z]{1,5}", message = "{validation.banknote.seriesLetters}")
    private String series = "B";

    @NotBlank(message = "{validation.banknote.serial}")
    @Pattern(regexp = "[A-Za-z0-9-]{3,50}", message = "{validation.banknote.validCode}")
    private String serialNumber;

    public Integer getDenomination() { return denomination; }
    public void setDenomination(Integer denomination) { this.denomination = denomination; }
    public String getSeries() { return series; }
    public void setSeries(String series) { this.series = series; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
}
