package com.elara.spring.app.bankapp.entities;

import jakarta.validation.constraints.AssertTrue;

import java.math.BigDecimal;
import java.util.List;

public class AccountForm {

    private AccountType accountType;
    private BigDecimal initialDeposit;
    @AssertTrue(message = "Debes aceptar los términos y condiciones")
    private Boolean termsAccepted;

    public Boolean getTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(Boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(BigDecimal initialDeposit) {
        this.initialDeposit = initialDeposit;
    }
}
