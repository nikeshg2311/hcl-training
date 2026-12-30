package com.hcl.shipping;

public interface ConfirmationEmail {
    void send(String recipient, int feeInRupees);
}
