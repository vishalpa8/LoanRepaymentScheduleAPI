package com.xtracap.LoanRepaymentScheduleAPI.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum RepaymentType {
    WEEKLY,
    MONTHLY;


    //Handling here casing for repayment types like monthly,MonThlY,.. etc.
    @JsonCreator
    public static RepaymentType fromString(String value) {
        return value == null ? null : RepaymentType.valueOf(value.toUpperCase());
    }
}