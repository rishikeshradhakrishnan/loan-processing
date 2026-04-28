package com.antcapital.loan.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "shippingaddress")
    private String shippingAddress;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "level")
    private String level;

    @Column(name = "email")
    private String email;

    @Column(name = "creditscore")
    private Long creditScore;

    public Customer() {
    }

    public Customer(Long id, String name, String shippingAddress, String telephone,
                    String level, String email, Long creditScore) {
        this.id = id;
        this.name = name;
        this.shippingAddress = shippingAddress;
        this.telephone = telephone;
        this.level = level;
        this.email = email;
        this.creditScore = creditScore;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Long creditScore) {
        this.creditScore = creditScore;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Customer)) {
            return false;
        }
        Customer that = (Customer) o;
        return Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(shippingAddress, that.shippingAddress)
                && Objects.equals(telephone, that.telephone)
                && Objects.equals(level, that.level)
                && Objects.equals(email, that.email)
                && Objects.equals(creditScore, that.creditScore);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, shippingAddress, telephone, level, email, creditScore);
    }

    @Override
    public String toString() {
        return "Customer{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", level='" + level + '\''
                + ", creditScore=" + creditScore
                + '}';
    }
}
