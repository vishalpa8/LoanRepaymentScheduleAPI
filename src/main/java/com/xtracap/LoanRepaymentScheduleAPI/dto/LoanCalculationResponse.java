package com.xtracap.LoanRepaymentScheduleAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanCalculationResponse {
    
    private BigDecimal totalLoanAmount;
    private BigDecimal totalInterest;
    private BigDecimal totalAmountWithInterest;
    private BigDecimal emiAmount;
    private Integer totalInstallments;
    private BigDecimal rateOfInterest;
    private String repaymentFrequency;
    private List<RepaymentsSchedule> repaymentSchedule;
}