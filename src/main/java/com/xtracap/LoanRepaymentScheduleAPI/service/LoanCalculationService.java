package com.xtracap.LoanRepaymentScheduleAPI.service;

import com.xtracap.LoanRepaymentScheduleAPI.dto.LoanCalculationRequest;
import com.xtracap.LoanRepaymentScheduleAPI.dto.LoanCalculationResponse;
import com.xtracap.LoanRepaymentScheduleAPI.dto.RepaymentsSchedule;
import com.xtracap.LoanRepaymentScheduleAPI.exception.LoanCalculationException;
import com.xtracap.LoanRepaymentScheduleAPI.model.InternalRepaymentCalculation;
import com.xtracap.LoanRepaymentScheduleAPI.model.RepaymentType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
public class LoanCalculationService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final MathContext MATH_CONTEXT = new MathContext(10, RoundingMode.HALF_UP);
    
    private static final BigDecimal WEEKS_PER_YEAR = new BigDecimal("52");
    private static final BigDecimal DAYS_PER_YEAR = new BigDecimal("365");
    private static final BigDecimal DAYS_PER_WEEK = new BigDecimal("7");
    private static final BigDecimal MONTHS_PER_YEAR = new BigDecimal("12");
    
    public LoanCalculationResponse calculateLoanRepaymentSchedule(LoanCalculationRequest request) {
        try {
            log.info("Calculating loan repayment schedule for amount: {}, tenure: {} months, rate: {}%, type: {}", 
                    request.getLoanAmount(), request.getTenureInMonths(), request.getRateOfInterest(), request.getRepaymentType());
            
            validateRequest(request);
            
            BigDecimal principal = request.getLoanAmount();
            BigDecimal annualRate = request.getRateOfInterest();
            Integer tenureMonths = request.getTenureInMonths();
            RepaymentType repaymentType = request.getRepaymentType();
            
            int totalInstallments = calculateTotalInstallments(tenureMonths, repaymentType);
            
            BigDecimal emiAmount = calculateEMI(principal, annualRate, totalInstallments, repaymentType);
            
            List<InternalRepaymentCalculation> internalSchedule = generateInternalRepaymentSchedule(
                    principal, emiAmount, annualRate, totalInstallments, repaymentType);
            
            BigDecimal totalInterest = internalSchedule.stream()
                    .map(InternalRepaymentCalculation::getDueInterest)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            List<RepaymentsSchedule> schedule = convertToPublicSchedule(internalSchedule);
            
            BigDecimal totalAmount = principal.add(totalInterest);
            
            LoanCalculationResponse response = new LoanCalculationResponse();
            response.setTotalLoanAmount(principal.setScale(SCALE, ROUNDING_MODE));
            response.setTotalInterest(totalInterest.setScale(SCALE, ROUNDING_MODE));
            response.setTotalAmountWithInterest(totalAmount.setScale(SCALE, ROUNDING_MODE));
            response.setEmiAmount(emiAmount);
            response.setTotalInstallments(totalInstallments);
            response.setRateOfInterest(request.getRateOfInterest());
            response.setRepaymentFrequency(repaymentType.name());
            response.setRepaymentSchedule(schedule);
            
            log.info("Loan calculation completed successfully. Total installments: {}, Total interest: {}", 
                    totalInstallments, totalInterest);
            
            return response;
            
        } catch (Exception e) {
            log.error("Error calculating loan repayment schedule", e);
            throw new LoanCalculationException("Failed to calculate loan repayment schedule: " + e.getMessage(), e);
        }
    }
    
    private void validateRequest(LoanCalculationRequest request) {
        if (request.getLoanAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new LoanCalculationException("Loan amount must be greater than 0");
        }
        if (request.getTenureInMonths() <= 0) {
            throw new LoanCalculationException("Tenure must be greater than 0 months");
        }
        if (request.getRateOfInterest().compareTo(BigDecimal.ZERO) < 0) {
            throw new LoanCalculationException("Rate of interest cannot be negative");
        }
        if (request.getRateOfInterest().compareTo(new BigDecimal("100")) > 0) {
            throw new LoanCalculationException("Rate of interest cannot exceed 100%");
        }
    }
    
    private int calculateTotalInstallments(int tenureMonths, RepaymentType repaymentType) {
        return switch (repaymentType) {
            case WEEKLY -> {
                BigDecimal weeksInTenure = new BigDecimal(tenureMonths)
                        .multiply(WEEKS_PER_YEAR)
                        .divide(MONTHS_PER_YEAR, SCALE, ROUNDING_MODE);
                yield (int) Math.ceil(weeksInTenure.doubleValue());
            }
            case MONTHLY -> tenureMonths;
        };
    }
    
    private BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRate, int totalInstallments, RepaymentType repaymentType) {
        BigDecimal periodicRate = calculatePeriodicRate(annualRate, repaymentType);

        if (periodicRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(new BigDecimal(totalInstallments), SCALE, ROUNDING_MODE);
        }
        
        // EMI = P * [r(1+r)^n] / [(1+r)^n - 1]
        // Where P = Principal, r = periodic rate, n = number of installments
        BigDecimal onePlusR = BigDecimal.ONE.add(periodicRate);
        BigDecimal onePlusRPowerN = onePlusR.pow(totalInstallments, MATH_CONTEXT);
        
        BigDecimal numerator = principal.multiply(periodicRate).multiply(onePlusRPowerN);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, SCALE, ROUNDING_MODE);
    }
    
    private BigDecimal calculatePeriodicRate(BigDecimal annualRate, RepaymentType repaymentType) {
        BigDecimal annualDecimalRate = annualRate.divide(new BigDecimal("100"), 10, ROUNDING_MODE);
        
        return switch (repaymentType) {
            case MONTHLY -> {
                yield annualDecimalRate.divide(MONTHS_PER_YEAR, 10, ROUNDING_MODE);
            }
            case WEEKLY -> {
                yield annualDecimalRate.divide(DAYS_PER_YEAR, 10, ROUNDING_MODE)
                        .multiply(DAYS_PER_WEEK);
            }
        };
    }
    
    private List<InternalRepaymentCalculation> generateInternalRepaymentSchedule(
            BigDecimal principal, BigDecimal emiAmount, BigDecimal annualRate, 
            int totalInstallments, RepaymentType repaymentType) {
        
        List<InternalRepaymentCalculation> schedule = new ArrayList<>();
        BigDecimal remainingPrincipal = principal;
        LocalDate currentDate = LocalDate.now();
        
        BigDecimal periodicRate = calculatePeriodicRate(annualRate, repaymentType);
        
        for (int i = 1; i <= totalInstallments; i++) {
            LocalDate dueDate = calculateDueDate(currentDate, i, repaymentType);
            
            BigDecimal outstandingAtStart = remainingPrincipal;
            
            BigDecimal periodInterest = remainingPrincipal.multiply(periodicRate)
                    .setScale(SCALE, ROUNDING_MODE);
            
            BigDecimal principalPayment = emiAmount.subtract(periodInterest);
            BigDecimal currentEmi = emiAmount;
            
            if (i == totalInstallments || principalPayment.compareTo(remainingPrincipal) >= 0) {
                principalPayment = remainingPrincipal;
                currentEmi = principalPayment.add(periodInterest);
            }
            
            remainingPrincipal = remainingPrincipal.subtract(principalPayment);
            
            if (remainingPrincipal.compareTo(BigDecimal.ZERO) < 0) {
                remainingPrincipal = BigDecimal.ZERO;
            }
            
            InternalRepaymentCalculation entry = new InternalRepaymentCalculation();
            entry.setSno(i);
            entry.setDate(dueDate.format(DATE_FORMATTER));
            entry.setDay(dueDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
            entry.setTotalPrincipalAmount(outstandingAtStart.setScale(SCALE, ROUNDING_MODE));
            entry.setDueInterest(periodInterest.setScale(SCALE, ROUNDING_MODE));
            entry.setEmi(currentEmi.setScale(SCALE, ROUNDING_MODE));
            entry.setLeftPrincipalAmount(remainingPrincipal.setScale(SCALE, ROUNDING_MODE));
            
            schedule.add(entry);
            
            if (remainingPrincipal.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
        }
        
        return schedule;
    }

    private List<RepaymentsSchedule> convertToPublicSchedule(List<InternalRepaymentCalculation> internalSchedule) {
        return internalSchedule.stream()
                .map(internal -> new RepaymentsSchedule(
                        internal.getSno(),
                        internal.getDate(),
                        internal.getDay(),
                        internal.getTotalPrincipalAmount(),
                        internal.getDueInterest(),
                        internal.getEmi(),
                        internal.getLeftPrincipalAmount()
                ))
                .toList();
    }
    
    private LocalDate calculateDueDate(LocalDate startDate, int installmentNumber, RepaymentType repaymentType) {
        return switch (repaymentType) {
            case WEEKLY -> startDate.plusWeeks(installmentNumber);
            case MONTHLY -> startDate.plusMonths(installmentNumber);
        };
    }
}