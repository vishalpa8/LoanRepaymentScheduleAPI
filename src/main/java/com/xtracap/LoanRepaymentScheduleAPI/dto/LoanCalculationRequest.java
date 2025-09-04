package com.xtracap.LoanRepaymentScheduleAPI.dto;

import com.xtracap.LoanRepaymentScheduleAPI.model.RepaymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanCalculationRequest {
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "0.01", message = "Loan amount must be greater than 0")
    private BigDecimal loanAmount;
    
    @NotNull(message = "Tenure is required")
    @Min(value = 1, message = "Tenure must be at least 1 month")
    private Integer tenureInMonths;
    
    @NotNull(message = "Rate of interest is required")
    @DecimalMin(value = "0.0", message = "Rate of interest cannot be negative")
    private BigDecimal rateOfInterest;
    
    @NotNull(message = "Repayment type is required")
    private RepaymentType repaymentType;
}