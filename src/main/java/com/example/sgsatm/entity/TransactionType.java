package com.example.sgsatm.entity;

public enum TransactionType {
    WITHDRAWAL("Retiro"),
    DEPOSIT("Depósito"),
    TRANSFER("Transferencia"),
    SERVICE_PAYMENT("Pago de servicio");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
