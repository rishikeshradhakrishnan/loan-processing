package com.antcapital.loan.rest.web;

import com.antcapital.loan.models.Customer;

import java.util.Objects;

public class CustomerDto {

    private Long id;
    private String name;
    private String shippingAddress;
    private String telephone;
    private String level;
    private String email;
    private Long creditScore;

    public CustomerDto() {
    }

    public CustomerDto(Long id, String name, String shippingAddress, String telephone,
                       String level, String email, Long creditScore) {
        this.id = id;
        this.name = name;
        this.shippingAddress = shippingAddress;
        this.telephone = telephone;
        this.level = level;
        this.email = email;
        this.creditScore = creditScore;
    }

    public static CustomerDto from(Customer c) {
        return new CustomerDto(
                c.getId(),
                c.getName(),
                c.getShippingAddress(),
                c.getTelephone(),
                c.getLevel(),
                c.getEmail(),
                c.getCreditScore());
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
        if (!(o instanceof CustomerDto)) {
            return false;
        }
        CustomerDto that = (CustomerDto) o;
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
        return "CustomerDto{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", level='" + level + '\''
                + ", creditScore=" + creditScore
                + '}';
    }
}
