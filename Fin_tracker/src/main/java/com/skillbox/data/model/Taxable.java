package com.skillbox.data.model;

import java.math.BigDecimal;


public class Taxable {
    private BigDecimal taxRate;

    public Taxable() {}

    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
}
