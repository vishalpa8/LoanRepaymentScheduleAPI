package com.xtracap.LoanRepaymentScheduleAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentsSchedule {
    
    private Integer sno;
    private String date;
    private String day;
    private BigDecimal outstandingLoanAmountOnStartDay;
    private BigDecimal dueInterest;
    private BigDecimal emi;
    private BigDecimal outstandingLoanAmountOnEndDay;
}