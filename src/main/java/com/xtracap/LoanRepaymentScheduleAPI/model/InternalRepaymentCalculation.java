package com.xtracap.LoanRepaymentScheduleAPI.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InternalRepaymentCalculation {
    
    private Integer sno;
    private String date;
    private String day;
    private BigDecimal totalPrincipalAmount;
    private BigDecimal dueInterest;  // Used for internal calculations only
    private BigDecimal emi;
    private BigDecimal leftPrincipalAmount;
}