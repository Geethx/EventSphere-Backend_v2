package com.eventsphere.superadmin.payouts.web;

import jakarta.validation.constraints.NotBlank;

public class MarkPaidRequest {

    @NotBlank
    private String transactionRef;

    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
}
