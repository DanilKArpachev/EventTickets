package org.example.model;

public class Customer extends BaseEntity {

    private final String name;
    private final String email;
    private final String phone;

    public Customer(int id, String name, String email, String phone) {
        super(id);
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
