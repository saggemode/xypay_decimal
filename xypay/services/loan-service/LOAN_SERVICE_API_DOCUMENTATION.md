# Loan Service API Documentation

## Overview
The Loan Service provides comprehensive loan origination, approval workflow, repayment management, interest calculation, credit scoring, risk assessment, and credit bureau integration capabilities.

## Base URL
```
http://localhost:8083/api/v1
```

## Authentication
All endpoints require JWT authentication. Include the token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## Endpoints

### 1. Loan Application Management

#### Submit Loan Application
```http
POST /loans/apply
Content-Type: application/json

{
  "customerId": "uuid",
  "accountId": "uuid",
  "loanType": "PERSONAL|BUSINESS|MORTGAGE|AUTO",
  "requestedAmount": 50000.00,
  "loanTenureMonths": 24,
  "purpose": "Home improvement",
  "monthlyIncome": 8000.00,
  "employmentStatus": "EMPLOYED|SELF_EMPLOYED|UNEMPLOYED|RETIRED",
  "employerName": "ABC Company",
  "employmentDurationMonths": 36,
  "existingLoans": 10000.00,
  "existingMonthlyPayments": 500.00,
  "description": "Additional details"
}
```

#### Get Loan Application Status
```http
GET /loans/applications/{applicationId}
```

#### Approve Loan Application
```http
POST /loans/applications/{applicationId}/approve
```

#### Reject Loan Application
```http
POST /loans/applications/{applicationId}/reject?reason=Insufficient income
```

### 2. Loan Workflow Management

#### Initialize Loan Workflow
```http
POST /loan-workflow/applications/{applicationId}/initialize?productCode=PERSONAL_001
```

#### Get Workflow Stages
```http
GET /loan-workflow/applications/{applicationId}/stages
```

#### Get Current Stage
```http
GET /loan-workflow/applications/{applicationId}/current-stage
```

#### Update Stage Status
```http
PUT /loan-workflow/stages/{stageId}/status?status=COMPLETED&notes=Document verified&decision=APPROVED
```

#### Process Automated Stage
```http
POST /loan-workflow/stages/{stageId}/process-automated
```

#### Check Workflow Completion
```http
GET /loan-workflow/applications/{applicationId}/is-complete
```

### 3. Loan Product Management

#### Create Loan Product
```http
POST /loan-products
Content-Type: application/json

{
  "productCode": "PERSONAL_001",
  "productName": "Personal Loan Premium",
  "productDescription": "Flexible personal loan with competitive rates",
  "loanType": "PERSONAL",
  "interestType": "FIXED",
  "interestCalculationMethod": "REDUCING_BALANCE",
  "compoundingFrequency": "MONTHLY",
  "minInterestRate": 0.08,
  "maxInterestRate": 0.20,
  "defaultInterestRate": 0.12,
  "minLoanAmount": 10000.00,
  "maxLoanAmount": 500000.00,
  "minTenureMonths": 6,
  "maxTenureMonths": 60,
  "repaymentFrequency": "MONTHLY",
  "gracePeriodDays": 7,
  "latePaymentFee": 50.00,
  "latePaymentFeeType": "FIXED",
  "earlyPaymentPenalty": 0.02,
  "earlyPaymentPenaltyType": "PERCENTAGE",
  "processingFee": 0.01,
  "processingFeeType": "PERCENTAGE",
  "requiresCollateral": false,
  "collateralTypes": "[]",
  "minCreditScore": 600,
  "maxCreditScore": 850,
  "minMonthlyIncome": 3000.00,
  "maxDebtToIncomeRatio": 0.4,
  "islamicStructure": null,
  "riskCategory": "MEDIUM",
  "isActive": true,
  "isDigitalOnly": false,
  "requiresGuarantor": false,
  "maxGuarantors": 0,
  "approvalWorkflow": "[\"INITIAL_REVIEW\",\"CREDIT_ASSESSMENT\",\"FINAL_APPROVAL\"]",
  "requiredDocuments": "[\"ID_PROOF\",\"INCOME_PROOF\",\"BANK_STATEMENT\"]",
  "termsAndConditions": "Standard terms and conditions apply",
  "createdBy": "admin",
  "updatedBy": "admin"
}
```

#### Get All Loan Products
```http
GET /loan-products?loanType=PERSONAL&isActive=true
```

#### Get Loan Product by ID
```http
GET /loan-products/{productId}
```

#### Get Loan Product by Code
```http
GET /loan-products/code/{productCode}
```

#### Update Loan Product
```http
PUT /loan-products/{productId}
Content-Type: application/json
```

#### Delete Loan Product
```http
DELETE /loan-products/{productId}
```

#### Activate/Deactivate Product
```http
POST /loan-products/{productId}/activate
POST /loan-products/{productId}/deactivate
```

#### Get Eligible Products
```http
GET /loan-products/eligible?loanType=PERSONAL&amount=50000&creditScore=700
```

### 4. Risk Assessment

#### Assess Risk
```http
POST /risk-assessment/assess
Content-Type: application/json

{
  "customerId": "uuid",
  "loanAmount": 50000.00,
  "loanType": "PERSONAL",
  "monthlyIncome": 8000.00,
  "existingMonthlyPayments": 500.00,
  "collateralValue": 0.00,
  "industry": "TECHNOLOGY",
  "employmentDurationMonths": 36,
  "employmentStatus": "EMPLOYED",
  "employerName": "ABC Company",
  "businessType": null,
  "businessYears": null,
  "annualRevenue": null,
  "collateralType": null,
  "collateralDescription": null,
  "guarantorName": null,
  "guarantorPhone": null,
  "guarantorIncome": null,
  "guarantorEmploymentStatus": null,
  "purpose": "Home improvement",
  "description": "Additional details"
}
```

#### Get Customer Risk Profile
```http
GET /risk-assessment/customer/{customerId}/risk-profile
```

#### Update Risk Factors
```http
POST /risk-assessment/customer/{customerId}/update-risk-factors
Content-Type: application/json

{
  "employmentStability": "STABLE",
  "industryRisk": "LOW",
  "debtToIncomeRatio": 0.2
}
```

#### Get Portfolio Risk Summary
```http
GET /risk-assessment/portfolio/risk-summary
```

### 5. Credit Bureau Integration

#### Get Credit Report
```http
GET /credit-bureau/customer/{customerId}/report
```

#### Get Credit Score
```http
GET /credit-bureau/customer/{customerId}/score
```

#### Get Credit History
```http
GET /credit-bureau/customer/{customerId}/history
```

#### Verify Identity
```http
POST /credit-bureau/customer/{customerId}/verify-identity
Content-Type: application/json

{
  "ssn": "123-45-6789",
  "dateOfBirth": "1990-01-01",
  "fullName": "John Doe"
}
```

#### Get Fraud Alerts
```http
GET /credit-bureau/customer/{customerId}/fraud-alerts
```

### 6. Loan Management

#### Get Loan Details
```http
GET /loans/{loanId}
```

#### Get Customer Loans
```http
GET /loans/customer/{customerId}
```

#### Disburse Loan
```http
POST /loans/{loanId}/disburse
```

#### Process Loan Payment
```http
POST /loans/payments
Content-Type: application/json

{
  "loanId": "uuid",
  "customerId": "uuid",
  "accountId": "uuid",
  "paymentAmount": 2500.00,
  "paymentMethod": "BANK_TRANSFER",
  "dueDate": "2024-02-01",
  "description": "Monthly payment",
  "externalReference": "TXN123456"
}
```

#### Get Loan Payments
```http
GET /loans/{loanId}/payments
```

### 7. Repayment Schedule Management

#### Generate Repayment Schedule
```http
POST /repayment/loans/{loanId}/generate-schedule
```

#### Get Repayment Schedule
```http
GET /repayment/loans/{loanId}/schedule
```

#### Get Pending Payments
```http
GET /repayment/loans/{loanId}/pending
```

#### Get Overdue Payments
```http
GET /repayment/loans/{loanId}/overdue
```

#### Process Payment
```http
POST /repayment/loans/{loanId}/payments/{installmentNumber}
Content-Type: application/json

{
  "paymentAmount": 2500.00,
  "paymentMethod": "BANK_TRANSFER"
}
```

#### Process Partial Payment
```http
POST /repayment/loans/{loanId}/payments/{installmentNumber}/partial
Content-Type: application/json

{
  "paymentAmount": 1000.00,
  "paymentMethod": "BANK_TRANSFER"
}
```

#### Calculate Late Payment Fee
```http
GET /repayment/loans/{loanId}/payments/{installmentNumber}/late-fee
```

#### Calculate Early Payment Penalty
```http
GET /repayment/loans/{loanId}/payments/{installmentNumber}/early-penalty
```

#### Get Payment History
```http
GET /repayment/loans/{loanId}/history
```

#### Reschedule Payments
```http
POST /repayment/loans/{loanId}/reschedule
Content-Type: application/json

{
  "newTenureMonths": 36
}
```

#### Apply Grace Period
```http
POST /repayment/loans/{loanId}/grace-period
Content-Type: application/json

{
  "gracePeriodDays": 7
}
```

### 8. Interest Calculation

#### Calculate Monthly Payment
```http
POST /interest/calculate-monthly-payment
Content-Type: application/json

{
  "principal": 50000.00,
  "annualRate": 0.12,
  "months": 24
}
```

#### Calculate Interest Accrued
```http
POST /interest/calculate-accrued
Content-Type: application/json

{
  "principal": 50000.00,
  "rate": 0.12,
  "fromDate": "2024-01-01",
  "toDate": "2024-01-31"
}
```

#### Calculate Effective Interest Rate
```http
POST /interest/calculate-effective-rate
Content-Type: application/json

{
  "principal": 50000.00,
  "totalInterest": 6000.00,
  "months": 24
}
```

### 9. Credit Scoring

#### Calculate Credit Score
```http
POST /loans/credit-score
Content-Type: application/json

{
  "customerId": "uuid",
  "monthlyIncome": 8000.00,
  "existingLoans": 10000.00,
  "existingMonthlyPayments": 500.00,
  "employmentStatus": "EMPLOYED",
  "employmentDurationMonths": 36,
  "employerName": "ABC Company",
  "requestedLoanAmount": 50000.00,
  "requestedLoanTenureMonths": 24,
  "loanType": "PERSONAL",
  "purpose": "Home improvement"
}
```

## Response Format

All API responses follow this format:

### Success Response
```json
{
  "success": true,
  "data": { ... },
  "message": "Operation completed successfully"
}
```

### Error Response
```json
{
  "success": false,
  "error": "Error message",
  "code": "ERROR_CODE"
}
```

## Error Codes

| Code | Description |
|------|-------------|
| LOAN_NOT_FOUND | Loan not found |
| APPLICATION_NOT_FOUND | Loan application not found |
| INVALID_STATUS | Invalid loan status for operation |
| INSUFFICIENT_FUNDS | Insufficient funds for operation |
| CREDIT_SCORE_TOO_LOW | Credit score below minimum requirement |
| RISK_TOO_HIGH | Risk assessment too high for approval |
| DOCUMENT_REQUIRED | Required document missing |
| WORKFLOW_NOT_COMPLETE | Workflow not completed |

## Rate Limiting

- 1000 requests per hour per API key
- 100 requests per minute per IP address

## Webhooks

The service publishes events to Kafka topics:

- `loan-events`: Loan lifecycle events
- `payment-events`: Payment processing events
- `risk-events`: Risk assessment events
- `workflow-events`: Workflow stage events

## Health Check

```http
GET /health
```

Returns service health status and version information.

## Configuration

Key configuration properties:

```properties
# Credit Bureau Integration
credit.bureau.api.url=https://api.creditbureau.com
credit.bureau.api.key=your-api-key

# Interest Calculation
interest.calculation.precision=8
interest.calculation.rounding=HALF_UP

# Risk Assessment
risk.assessment.threshold.low=30
risk.assessment.threshold.medium=60
risk.assessment.threshold.high=80

# Workflow
workflow.auto.process=true
workflow.timeout.hours=24
```

## Testing

Use the provided test endpoints for integration testing:

```http
GET /test/loans/health
GET /test/credit-bureau/health
GET /test/risk-assessment/health
```
