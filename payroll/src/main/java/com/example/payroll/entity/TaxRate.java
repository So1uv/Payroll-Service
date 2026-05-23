package com.example.payroll.entity;

import jakarta.persistence.*;

@Entity
public class TaxRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private Double rate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Double getRate() { return rate; }
    public void setRate(Double rate) { this.rate = rate; }
}
