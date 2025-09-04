package com.xtracap.LoanRepaymentScheduleAPI;

import com.xtracap.LoanRepaymentScheduleAPI.dto.LoanCalculationRequest;
import com.xtracap.LoanRepaymentScheduleAPI.dto.LoanCalculationResponse;
import com.xtracap.LoanRepaymentScheduleAPI.dto.RepaymentsSchedule;
import com.xtracap.LoanRepaymentScheduleAPI.model.RepaymentType;
import com.xtracap.LoanRepaymentScheduleAPI.service.LoanCalculationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoanCalculationServiceTest {

    private final LoanCalculationService loanCalculationService = new LoanCalculationService();

    @Test
    void testMonthlyLoanCalculation() {
        // Arrange
        LoanCalculationRequest request = new LoanCalculationRequest();
        request.setLoanAmount(new BigDecimal("100000"));
        request.setTenureInMonths(12);
        request.setRateOfInterest(new BigDecimal("12"));
        request.setRepaymentType(RepaymentType.MONTHLY);

        // Act
        LoanCalculationResponse response = loanCalculationService.calculateLoanRepaymentSchedule(request);

        // Assert
        assertNotNull(response);
        assertEquals(new BigDecimal("100000.00"), response.getTotalLoanAmount());
        assertEquals(12, response.getTotalInstallments());
        assertEquals("MONTHLY", response.getRepaymentFrequency());
        assertNotNull(response.getRepaymentSchedule());
        assertEquals(12, response.getRepaymentSchedule().size());

        // Verify first schedule entry has all required fields
        RepaymentsSchedule firstEntry = response.getRepaymentSchedule().get(0);
        assertNotNull(firstEntry.getSno());
        assertNotNull(firstEntry.getDate());
        assertNotNull(firstEntry.getDay());
        assertNotNull(firstEntry.getOutstandingLoanAmountOnStartDay());
        assertNotNull(firstEntry.getDueInterest());
        assertNotNull(firstEntry.getEmi());
        assertNotNull(firstEntry.getOutstandingLoanAmountOnEndDay());

        // Verify serial numbers are sequential
        for (int i = 0; i < response.getRepaymentSchedule().size(); i++) {
            assertEquals(i + 1, response.getRepaymentSchedule().get(i).getSno());
        }

        // Verify last entry has zero outstanding amount
        RepaymentsSchedule lastEntry = response.getRepaymentSchedule().get(response.getRepaymentSchedule().size() - 1);
        assertEquals(new BigDecimal("0.00"), lastEntry.getOutstandingLoanAmountOnEndDay());
    }

    @Test
    void testWeeklyLoanCalculation() {
        // Arrange
        LoanCalculationRequest request = new LoanCalculationRequest();
        request.setLoanAmount(new BigDecimal("50000"));
        request.setTenureInMonths(6);
        request.setRateOfInterest(new BigDecimal("10"));
        request.setRepaymentType(RepaymentType.WEEKLY);

        // Act
        LoanCalculationResponse response = loanCalculationService.calculateLoanRepaymentSchedule(request);

        // Assert
        assertNotNull(response);
        assertEquals(new BigDecimal("50000.00"), response.getTotalLoanAmount());
        assertEquals("WEEKLY", response.getRepaymentFrequency());
        assertTrue(response.getTotalInstallments() > 6); // Weekly should have more installments than months
        assertNotNull(response.getRepaymentSchedule());

        // Verify all entries have required fields
        for (RepaymentsSchedule entry : response.getRepaymentSchedule()) {
            assertNotNull(entry.getSno());
            assertNotNull(entry.getDate());
            assertNotNull(entry.getDay());
            assertNotNull(entry.getOutstandingLoanAmountOnStartDay());
            assertNotNull(entry.getDueInterest());
            assertNotNull(entry.getEmi());
            assertNotNull(entry.getOutstandingLoanAmountOnEndDay());
        }
    }

    @Test
    void testZeroInterestRate() {
        // Arrange
        LoanCalculationRequest request = new LoanCalculationRequest();
        request.setLoanAmount(new BigDecimal("10000"));
        request.setTenureInMonths(10);
        request.setRateOfInterest(new BigDecimal("0"));
        request.setRepaymentType(RepaymentType.MONTHLY);

        // Act
        LoanCalculationResponse response = loanCalculationService.calculateLoanRepaymentSchedule(request);

        // Assert
        assertNotNull(response);
        assertEquals(new BigDecimal("0.00"), response.getTotalInterest());
        assertEquals(response.getTotalLoanAmount(), response.getTotalAmountWithInterest());
        
        // All due interest should be zero
        for (RepaymentsSchedule entry : response.getRepaymentSchedule()) {
            assertEquals(new BigDecimal("0.00"), entry.getDueInterest());
        }
    }
}