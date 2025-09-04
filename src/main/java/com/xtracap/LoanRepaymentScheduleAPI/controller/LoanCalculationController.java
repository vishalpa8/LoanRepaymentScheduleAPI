package com.xtracap.LoanRepaymentScheduleAPI.controller;

import com.xtracap.LoanRepaymentScheduleAPI.dto.LoanCalculationRequest;
import com.xtracap.LoanRepaymentScheduleAPI.dto.LoanCalculationResponse;
import com.xtracap.LoanRepaymentScheduleAPI.service.LoanCalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/loan")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class LoanCalculationController {
    
    private final LoanCalculationService loanCalculationService;
    
    @PostMapping("/calculate-repayment-schedule")
    public ResponseEntity<LoanCalculationResponse> calculateRepaymentSchedule(
            @Valid @RequestBody LoanCalculationRequest request) {
        
        log.info("Received loan calculation request: {}", request);
        
        LoanCalculationResponse response = loanCalculationService.calculateLoanRepaymentSchedule(request);
        
        log.info("Loan calculation completed successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Loan Repayment Schedule API is running successfully!");
    }
}