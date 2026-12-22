package model;

import lombok.Getter;
import lombok.ToString;

/**
 * Customer who places an order: first name, last name, email and address.
 */
@Getter
@ToString
public class Customer {
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String address;

    public Customer(String firstName, String lastName, String email, String address) {
        validate(firstName, lastName, email, address);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.address = address;
    }

    private void validate(String firstName, String lastName, String email, String address) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name cannot be null or blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Address cannot be null or blank");
        }
    }
}
