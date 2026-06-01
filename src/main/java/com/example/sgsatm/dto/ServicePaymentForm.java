package com.example.sgsatm.dto;

import jakarta.validation.constraints.NotBlank;

public class ServicePaymentForm {
    @NotBlank(message = "{validation.service.code}")
    private String customerCode;

    private String city;
    private String company;
    private String paymentMode = "DIRECTO";
    private boolean saveAsFrequent;
    private String frequentAlias;

    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public boolean isSaveAsFrequent() { return saveAsFrequent; }
    public void setSaveAsFrequent(boolean saveAsFrequent) { this.saveAsFrequent = saveAsFrequent; }

    public String getFrequentAlias() { return frequentAlias; }
    public void setFrequentAlias(String frequentAlias) { this.frequentAlias = frequentAlias; }
}
