package com.bank.model;

import java.time.LocalDateTime;
import java.util.UUID;


public class Customer {

    private final String id;
    private String firstName;
    private String lastName;
    private final String email;
    private String pin;               // hashed PIN for authentication
    private final LocalDateTime createdAt;

    // ── Constructor ───────────────────────────────────────────────
    public Customer(String firstName, String lastName, String email, String pin) {
        validateName(firstName, "First name");
        validateName(lastName, "Last name");
        validateEmail(email);
        validatePin(pin);

        this.id        = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email.toLowerCase().trim();
        this.pin       = hashPin(pin);   // never store plain PINs
        this.createdAt = LocalDateTime.now();
    }

    // ── Authentication ────────────────────────────────────────────

    /**
     * Verify a PIN attempt against the stored hash.
     * We never compare plain PINs directly.
     */
    public boolean verifyPin(String attempt) {
        return this.pin.equals(hashPin(attempt));
    }

    public void changePin(String oldPin, String newPin) {
        if (!verifyPin(oldPin)) {
            throw new IllegalArgumentException("Incorrect current PIN.");
        }
        validatePin(newPin);
        this.pin = hashPin(newPin);
    }

    // ── Private Validation & Helpers 

    private void validateName(String name, String field) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        if (name.trim().length() < 2) {
            throw new IllegalArgumentException(field + " must be at least 2 characters.");
        }
    }

    private void validateEmail(String email) {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
    }

    private void validatePin(String pin) {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        }
    }

    /**
     * Simple hash for PIN.
     * In a real app you'd use BCrypt .
     */
    private String hashPin(String pin) {
        int hash = 0;
        for (char c : ("BANK_SALT_" + pin).toCharArray()) {
            hash = 31 * hash + c;
        }
        return "H" + Math.abs(hash);
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getId()        { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getFullName()  { return firstName + " " + lastName; }
    public String getEmail()     { return email; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ── Setters ───────────────────────────────────────────────────
    public void setFirstName(String firstName) {
        validateName(firstName, "First name");
        this.firstName = firstName;
    }
    public void setLastName(String lastName) {
        validateName(lastName, "Last name");
        this.lastName = lastName;
    }

    @Override
    public String toString() {
        return String.format("Customer[%s] %s <%s>", id, getFullName(), email);
    }
}
