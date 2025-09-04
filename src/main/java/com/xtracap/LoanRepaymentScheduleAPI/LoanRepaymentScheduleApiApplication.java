package com.xtracap.LoanRepaymentScheduleAPI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class LoanRepaymentScheduleApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoanRepaymentScheduleApiApplication.class, args);
	}

}
