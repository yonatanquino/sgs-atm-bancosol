package com.example.sgsatm.entity;

public enum TransactionStatus {
    SUCCESS("Exitoso"),
    FAILED("Fallido");

    private final String label;

    TransactionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
