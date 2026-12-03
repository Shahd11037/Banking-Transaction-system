package com.bank.model;

import java.util.Objects;

/**
 * Represents a bank customer who owns one or more bank accounts.
 */
public class Customer {

    private int id;
    private String name;
    private String phone;

    /**
     * Default constructor.
     */
    public Customer() {
    }

    /**
     * Constructs a Customer with all fields.
     *
     * @param id    unique customer identifier
     * @param name  full name of the customer
     * @param phone contact phone number
     */
    public Customer(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    /**
     * Constructs a Customer prior to persistence (id assigned by database).
     *
     * @param name  full name of the customer
     * @param phone contact phone number
     */
    public Customer(String name, String phone) {
        this(0, name, phone);
    }

    /** @return customer database ID */
    public int getId() {
        return id;
    }

    /** @param id customer database ID */
    public void setId(int id) {
        this.id = id;
    }

    /** @return customer full name */
    public String getName() {
        return name;
    }

    /** @param name customer full name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return customer phone number */
    public String getPhone() {
        return phone;
    }

    /** @param phone customer phone number */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Customer customer)) {
            return false;
        }
        return id == customer.id
                && Objects.equals(name, customer.name)
                && Objects.equals(phone, customer.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, phone);
    }

    @Override
    public String toString() {
        return "Customer{id=" + id + ", name='" + name + "', phone='" + phone + "'}";
    }
}
