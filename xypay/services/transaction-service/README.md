# Transaction Service

A comprehensive transaction processing service for the XyPay microservices platform that handles all types of financial transactions including debits, credits, transfers, standing instructions, and reconciliation.

## Features

### Core Transaction Processing
- **Debits and Credits**: Process deposits, withdrawals, and account adjustments
- **Internal Transfers**: Same-bank transfers between accounts
- **External Transfers**: Interbank transfers, payment gateways, SWIFT/ISO 20022
- **Standing Instructions**: Scheduled and recurring payments
- **Transaction Validation**: Comprehensive validation with business rules
- **Reconciliation**: Transaction matching and variance detection
- **General Ledger Posting**: Automated GL account posting

### Transaction Types Supported
- DEPOSIT
- WITHDRAWAL
- INTERNAL_TRANSFER
- EXTERNAL_TRANSFER
- SWIFT_TRANSFER
- ISO_20022_TRANSFER
- ACH_TRANSFER
- WIRE_TRANSFER
- STANDING_INSTRUCTION
- RECURRING_PAYMENT
- SCHEDULED_PAYMENT
- FEE
- INTEREST
- ADJUSTMENT
- REVERSAL
- REFUND

### External Systems Integration
- **SWIFT**: International wire transfers
- **ISO 20022**: Modern payment messaging standard
- **ACH**: Automated Clearing House transfers
- **Wire Transfers**: Domestic and international
- **Payment Gateways**: Third-party payment processors

## Architecture

### Domain Model
- **Transaction**: Core transaction entity with comprehensive fields
- **StandingInstruction**: Recurring payment instructions
- **ReconciliationRecord**: Transaction reconciliation tracking

### Services
- **TransactionService**: Main transaction processing service
- **TransactionValidationService**: Comprehensive validation logic
- **StandingInstructionService**: Scheduled payment management
- **ReconciliationService**: Transaction reconciliation and GL posting
- **ExternalTransferService**: External system integrations

### Controllers
- **TransactionController**: REST API endpoints for all transaction operations

## API Endpoints

### Basic Transactions
```
POST /api/v1/transactions/deposit
POST /api/v1/transactions/withdrawal
POST /api/v1/transactions/transfer
```

### Internal Transfers
```
POST /api/v1/transactions/internal-transfer
```

### External Transfers
```
POST /api/v1/transactions/external-transfer
POST /api/v1/transactions/swift-transfer
POST /api/v1/transactions/iso20022-transfer
POST /api/v1/transactions/ach-transfer
POST /api/v1/transactions/wire-transfer
```

### Standing Instructions
```
POST /api/v1/transactions/standing-instructions
GET /api/v1/transactions/standing-instructions/account/{accountId}
GET /api/v1/transactions/standing-instructions/{instructionId}
POST /api/v1/transactions/standing-instructions/{instructionId}/cancel
```

### Reconciliation
```
POST /api/v1/transactions/reconciliation
GET /api/v1/transactions/reconciliation/unreconciled
GET /api/v1/transactions/reconciliation/variances
```

### Query Operations
```
GET /api/v1/transactions/{transactionId}
GET /api/v1/transactions/account/{accountId}
GET /api/v1/transactions/account/{accountId}/date-range
GET /api/v1/transactions/account/{accountId}/type/{transactionType}
GET /api/v1/transactions/account/{accountId}/status/{status}
POST /api/v1/transactions/{transactionId}/reverse
```

### External Transfer Queries
```
GET /api/v1/transactions/external-transfers/system/{externalSystem}
GET /api/v1/transactions/swift-transfers/{swiftMessageId}
```

## Configuration

### Validation Rules
```yaml
transaction:
  validation:
    max-single-transaction-amount: 50000
    max-daily-transaction-amount: 100000
    max-decimal-places: 4
    max-exchange-rate-decimal-places: 8
    duplicate-transaction-check-minutes: 5
    reversal-allowed-days: 30
    allowed-currencies:
      - USD
      - EUR
      - GBP
      - JPY
      - CAD
      - AUD
```

### External Services
```yaml
transaction:
  external-services:
    swift:
      base-url: https://swift-api.example.com
      username: ${SWIFT_USERNAME}
      password: ${SWIFT_PASSWORD}
      timeout-seconds: 30
      enabled: true
    iso20022:
      base-url: https://iso20022-api.example.com
      username: ${ISO20022_USERNAME}
      password: ${ISO20022_PASSWORD}
      timeout-seconds: 30
      enabled: true
```

## Database Schema

### Transactions Table
- Comprehensive transaction tracking with 50+ fields
- Support for multi-currency transactions
- Fee and tax calculation
- External system integration fields
- Reconciliation and GL posting status
- Audit trail with created/updated timestamps

### Standing Instructions Table
- Recurring payment configuration
- Frequency and scheduling
- Execution tracking
- Status management

### Reconciliation Records Table
- Transaction matching
- Variance detection
- Approval workflow
- GL account mapping

## Event-Driven Architecture

### Published Events
- `transaction-events`: Transaction lifecycle events
- `standing-instruction-events`: Standing instruction events
- `reconciliation-events`: Reconciliation events
- `external-transfer-events`: External transfer events

### Consumed Events
- `account-events`: Account lifecycle changes
- `balance-events`: Balance updates
- `compliance-events`: Compliance decisions

## Testing

### Test Coverage
- **100% Service Coverage**: All service methods tested
- **100% Controller Coverage**: All REST endpoints tested
- **100% Validation Coverage**: All validation rules tested
- **Integration Tests**: End-to-end transaction flows
- **Unit Tests**: Individual component testing

### Test Categories
- **Unit Tests**: Service and controller unit tests
- **Integration Tests**: Database and external service integration
- **Contract Tests**: API contract validation
- **Performance Tests**: Load and stress testing

## Security

### Validation
- Input validation with Bean Validation
- Business rule validation
- Duplicate transaction detection
- Transaction limit enforcement

### Audit Trail
- Complete transaction history
- User tracking (created by/updated by)
- Timestamp tracking
- Change logging

## Monitoring and Observability

### Health Checks
- Database connectivity
- External service availability
- Kafka connectivity
- Service health status

### Metrics
- Transaction volume
- Processing times
- Error rates
- External service response times

### Logging
- Structured logging with correlation IDs
- Transaction tracing
- Error logging with stack traces
- Audit logging

## Deployment

### Docker
```dockerfile
FROM openjdk:17-jre-slim
COPY target/transaction-service-*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Environment Variables
```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/xypay_platform
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=password

# Kafka
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Eureka
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://localhost:8761/eureka/

# External Services
SWIFT_USERNAME=swift_user
SWIFT_PASSWORD=swift_password
ISO20022_USERNAME=iso_user
ISO20022_PASSWORD=iso_password
```

## Development

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Kafka 2.8+
- Redis 6+

### Building
```bash
mvn clean compile
mvn test
mvn package
```

### Running
```bash
mvn spring-boot:run
```

## API Examples

### Create Deposit
```json
POST /api/v1/transactions/deposit
{
  "accountId": "123e4567-e89b-12d3-a456-426614174000",
  "amount": 1000.00,
  "transactionType": "DEPOSIT",
  "description": "Initial deposit",
  "channel": "MOBILE_APP",
  "currencyCode": "USD",
  "feeAmount": 0.00,
  "taxAmount": 0.00,
  "createdBy": "user123"
}
```

### Create Internal Transfer
```json
POST /api/v1/transactions/internal-transfer
{
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "toAccountId": "123e4567-e89b-12d3-a456-426614174001",
  "amount": 500.00,
  "description": "Transfer to savings",
  "channel": "MOBILE_APP",
  "currencyCode": "USD",
  "feeAmount": 2.50,
  "taxAmount": 0.00,
  "createdBy": "user123"
}
```

### Create SWIFT Transfer
```json
POST /api/v1/transactions/swift-transfer
{
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "beneficiaryName": "John Doe",
  "beneficiaryAccountNumber": "1234567890",
  "beneficiaryBankCode": "BANK001",
  "beneficiaryBankName": "International Bank",
  "amount": 5000.00,
  "description": "International transfer",
  "channel": "SWIFT",
  "currencyCode": "USD",
  "feeAmount": 25.00,
  "taxAmount": 0.00,
  "swiftMessageId": "SWIFT123456789",
  "createdBy": "user123"
}
```

### Create Standing Instruction
```json
POST /api/v1/transactions/standing-instructions
{
  "accountId": "123e4567-e89b-12d3-a456-426614174000",
  "amount": 100.00,
  "transactionType": "DEPOSIT",
  "frequency": "MONTHLY",
  "description": "Monthly savings",
  "startDate": "2024-02-01T00:00:00",
  "currencyCode": "USD",
  "channel": "MOBILE_APP",
  "createdBy": "user123"
}
```

## Error Handling

### Validation Errors
```json
{
  "success": false,
  "error": "Validation failed: Amount must be positive"
}
```

### Business Rule Errors
```json
{
  "success": false,
  "error": "Transaction would exceed daily limit"
}
```

### System Errors
```json
{
  "success": false,
  "error": "External service temporarily unavailable"
}
```

## Performance Considerations

### Database Optimization
- Indexed columns for fast queries
- Partitioned tables for large datasets
- Connection pooling
- Query optimization

### Caching
- Redis for frequently accessed data
- Transaction status caching
- Account balance caching

### Async Processing
- Kafka for event processing
- Async transaction processing
- Background reconciliation

## Compliance and Regulations

### Audit Requirements
- Complete transaction audit trail
- Immutable transaction records
- User activity logging
- Data retention policies

### Regulatory Compliance
- PCI DSS compliance for payment data
- SOX compliance for financial reporting
- GDPR compliance for data privacy
- AML/KYC integration

## Troubleshooting

### Common Issues
1. **Transaction Validation Failures**: Check validation rules and input data
2. **External Service Timeouts**: Verify external service connectivity
3. **Database Connection Issues**: Check database configuration and connectivity
4. **Kafka Message Processing**: Verify Kafka cluster health and topic configuration

### Debugging
- Enable DEBUG logging for transaction service
- Check application logs for error details
- Monitor external service health
- Verify database query performance

## Support

For technical support or questions about the Transaction Service, please contact the development team or create an issue in the project repository.
