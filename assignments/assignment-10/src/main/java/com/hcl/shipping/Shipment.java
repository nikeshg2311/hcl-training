package com.hcl.shipping;

public record Shipment(String email, int grams) {
    public Shipment {
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+[.][^@\\s]+")) {
            throw new IllegalArgumentException("A valid contact email is required");
        }
        if (grams <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
    }
}
