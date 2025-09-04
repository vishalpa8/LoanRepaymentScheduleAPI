# Loan Repayment Schedule API

A Spring Boot REST API that calculates loan repayment schedules based on loan amount, tenure, interest rate, and repayment frequency.

## Features

- Calculate loan repayment schedules for monthly and weekly payments
- Detailed repayment schedule with all required fields
- Input validation and error handling
- Support for various loan amounts and tenures
- RESTFul API design

## API Endpoints

### Calculate Repayment Schedule

**POST** `/api/v1/loan/calculate-repayment-schedule`

#### Request Body

```json
{
  "loanAmount": 100000,
  "tenureInMonths": 12,
  "rateOfInterest": 12,
  "repaymentType": "MONTHLY"
}
```

#### Request Parameters

- `loanAmount` (BigDecimal, required): The principal loan amount (must be > 0.01)
- `tenureInMonths` (Integer, required): Loan tenure in months (must be >= 1)
- `rateOfInterest` (BigDecimal, required): Annual interest rate as percentage (0-100)
- `repaymentType` (String, required): Either "MONTHLY" or "WEEKLY"

#### Response

```json
{
  "totalLoanAmount": 100000.00,
  "totalInterest": 6618.71,
  "totalAmount": 106618.71,
  "emiAmount": 8884.89,
  "totalInstallments": 12,
  "rateOfInterest": 12,
  "repaymentFrequency": "MONTHLY",
  "repaymentSchedule": [
    {
      "sno": 1,
      "date": "15-01-2025",
      "day": "Wednesday",
      "outstandingLoanAmountOnStartDay": 100000.00,
      "dueInterest": 1000.00,
      "emi": 8884.89,
      "outstandingLoanAmountOnEndDay": 92115.11
    },
    {
      "sno": 2,
      "date": "15-02-2025",
      "day": "Saturday",
      "outstandingLoanAmountOnStartDay": 92115.11,
      "dueInterest": 921.15,
      "emi": 8884.89,
      "outstandingLoanAmountOnEndDay": 84151.37
    }
    // ... more entries
  ]
}
```

#### Response Fields

**Main Response:**
- `totalLoanAmount`: Original loan principal amount
- `totalInterest`: Total interest to be paid over the loan tenure
- `totalAmount`: Total amount to be paid (principal + interest)
- `emiAmount`: Equated Monthly Installment (or weekly for weekly loans)
- `totalInstallments`: Total number of installments
- `rateOfInterest`: Annual interest rate
- `repaymentFrequency`: MONTHLY or WEEKLY
- `repaymentSchedule`: Array of repayment entries

**Repayment Schedule Entry:**
- `sno`: Serial number (starting from 1)
- `date`: Due date in dd-MM-yyyy format
- `day`: Day of the week (e.g., Monday, Tuesday)
- `outstandingLoanAmountOnStartDay`: Loan balance at start of the period
- `dueInterest`: Interest amount due for this period
- `emi`: EMI amount for this installment
- `outstandingLoanAmountOnEndDay`: Loan balance after this payment

### Health Check

**GET** `/api/v1/loan/health`

Returns a simple health check message.

## Running the Application

### Prerequisites

- Java 21 or higher
- Maven 3.6 or higher

### Build and Run

```bash
  #Clone the repository
git clone <repository-url>
cd LoanRepaymentScheduleAPI

# Build the application
mvn clean compile

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Running Tests

```bash
  mvn test
```

## API Testing

A Postman collection is included in the project (`Loan Repayment Schedule API.postman_collection.json`) with comprehensive test cases including:

- Monthly repayment calculations
- Weekly repayment calculations
- Large loan amounts
- Edge cases (minimum values, long tenure)
- Validation error scenarios

### Import Postman Collection

1. Open Postman
2. Click "Import"
3. Select the `Loan Repayment Schedule API.postman_collection.json` file
4. Set the `baseUrl` variable to `http://localhost:8080`

## Calculation Logic

### EMI Calculation

The API uses the standard EMI formula:

```
EMI = P × [r(1+r)^n] / [(1+r)^n - 1]
```

Where:
- P = Principal loan amount
- r = Periodic interest rate (annual rate / number of periods per year)
- n = Total number of installments

### Interest Calculation

- **Monthly**: Annual rate / 12
- **Weekly**: (Annual rate / 365) × 7

### Schedule Generation

For each installment:
1. Calculate interest on outstanding principal
2. Calculate principal payment (EMI - interest)
3. Update outstanding balance
4. Generate next due date based on repayment frequency

## Error Handling

The API includes comprehensive error handling:

- **400 Bad Request**: Invalid input parameters
- **500 Internal Server Error**: Calculation errors

Validation errors return detailed field-level error messages.

## Technology Stack

- **Java 21** [BigDecimal Internal class deeply used]
- **Spring Boot 3.5.5**
- **Spring Web** - REST API
- **Spring Validation** - Input validation
- **Lombok** - Boilerplate code reduction
- **Maven** - Build tool
- **JUnit 5** - Testing

## Project Structure

```
src/
├── main/
│   ├── java/com/xtracap/LoanRepaymentScheduleAPI/
│   │   ├── controller/          # REST controllers
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── exception/           # Exception handling
│   │   ├── model/               # Domain models
│   │   ├── service/             # Business logic
│   │   └── LoanRepaymentScheduleApiApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/                    # Test classes
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License.