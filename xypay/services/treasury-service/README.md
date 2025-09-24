# Enhanced Treasury & Liquidity Management Service

## Overview

The Enhanced Treasury & Liquidity Management Service provides comprehensive financial management capabilities including cash flow management, bank-to-bank settlements, investment and deposit management, FX trading, and real-time liquidity and risk monitoring.

## Features

### 🏦 Core Treasury Functions
- **Cash Flow Management**: Complete cash flow tracking, analysis, and projection
- **Bank-to-Bank Settlements**: SWIFT, ACH, RTGS, Fedwire, and SEPA support
- **Investment Management**: Bonds, stocks, mutual funds, CDs, money market, treasury bills
- **Deposit Management**: Savings, checking, time deposits, certificates of deposit
- **FX Trading**: Spot, forward, swap, and option trading with real-time P&L

### 📊 Monitoring & Analytics
- **Liquidity Monitoring**: Real-time liquidity position tracking and stress testing
- **Risk Management**: Comprehensive risk metrics including VaR, Expected Shortfall, and stress testing
- **Real-time Analytics**: Live dashboards and performance metrics
- **Regulatory Reporting**: Automated compliance and regulatory reporting

### 🔧 Technical Features
- **Microservices Architecture**: Scalable and maintainable service design
- **Event-Driven**: Kafka-based event streaming for real-time updates
- **RESTful APIs**: Comprehensive REST API with OpenAPI documentation
- **Security**: Role-based access control and audit logging
- **Monitoring**: Health checks, metrics, and alerting

## API Endpoints

### Cash Flow Management
```
POST   /api/v1/treasury/cash-flow/create
GET    /api/v1/treasury/cash-flow/currency/{currency}/date-range
GET    /api/v1/treasury/cash-flow/summary
GET    /api/v1/treasury/cash-flow/projection
PUT    /api/v1/treasury/cash-flow/{id}/status
```

### Bank Settlement
```
POST   /api/v1/treasury/bank-settlement/create
POST   /api/v1/treasury/bank-settlement/{id}/process
GET    /api/v1/treasury/bank-settlement/status/{status}
GET    /api/v1/treasury/bank-settlement/summary
GET    /api/v1/treasury/bank-settlement/pending
```

### Investment Management
```
POST   /api/v1/treasury/investment/create
GET    /api/v1/treasury/investment/currency/{currency}/status/{status}
GET    /api/v1/treasury/investment/summary
PUT    /api/v1/treasury/investment/{id}/value
GET    /api/v1/treasury/investment/returns
GET    /api/v1/treasury/investment/risk-analysis
```

### Deposit Management
```
POST   /api/v1/treasury/deposit/create
GET    /api/v1/treasury/deposit/currency/{currency}/status/{status}
GET    /api/v1/treasury/deposit/summary
PUT    /api/v1/treasury/deposit/{id}/balance
GET    /api/v1/treasury/deposit/interest-accrual
GET    /api/v1/treasury/deposit/bank-concentration
```

### FX Trading
```
POST   /api/v1/treasury/fx-trading/create
GET    /api/v1/treasury/fx-trading/currency/{currency}/status/{status}
GET    /api/v1/treasury/fx-trading/summary
GET    /api/v1/treasury/fx-trading/pnl
GET    /api/v1/treasury/fx-trading/exposure
PUT    /api/v1/treasury/fx-trading/{id}/status
```

### Liquidity Monitoring
```
POST   /api/v1/treasury/liquidity/calculate-position
POST   /api/v1/treasury/liquidity/analysis
GET    /api/v1/treasury/liquidity/dashboard
GET    /api/v1/treasury/liquidity/alerts
```

### Risk Monitoring
```
POST   /api/v1/treasury/risk/calculate-metrics
POST   /api/v1/treasury/risk/analysis
GET    /api/v1/treasury/risk/dashboard
GET    /api/v1/treasury/risk/alerts
```

### Treasury Dashboard
```
GET    /api/v1/treasury/dashboard/comprehensive
GET    /api/v1/treasury/dashboard/executive-summary
GET    /api/v1/treasury/dashboard/real-time-metrics
```

## Data Models

### Core Entities
- **CashFlow**: Tracks all cash inflows and outflows
- **BankSettlement**: Manages bank-to-bank payment settlements
- **Investment**: Investment portfolio management
- **Deposit**: Deposit account management
- **FXTrade**: Foreign exchange trading
- **LiquidityPosition**: Real-time liquidity tracking
- **RiskMetrics**: Comprehensive risk measurement

### Key Features
- **Multi-currency Support**: Full support for multiple currencies
- **Real-time Processing**: Live updates and calculations
- **Audit Trail**: Complete transaction history and audit logs
- **Risk Management**: Advanced risk metrics and monitoring
- **Regulatory Compliance**: Built-in compliance and reporting

## Configuration

### Application Properties
```yaml
treasury:
  service:
    name: treasury-service
    version: 2.0.0
    
  features:
    cash-flow-management: true
    bank-settlement: true
    investment-management: true
    deposit-management: true
    fx-trading: true
    liquidity-monitoring: true
    risk-monitoring: true
    
  limits:
    max-cash-flow-amount: 10000000
    max-settlement-amount: 5000000
    max-investment-amount: 25000000
    max-deposit-amount: 10000000
    max-fx-trade-amount: 5000000
```

### Database Schema
The service uses PostgreSQL with the following key tables:
- `cash_flows`
- `bank_settlements`
- `investments`
- `deposits`
- `fx_trades`
- `liquidity_positions`
- `risk_metrics`
- `treasury_positions`

## Security

### Authentication & Authorization
- JWT-based authentication
- Role-based access control (RBAC)
- API key authentication for external services
- OAuth2 integration support

### Data Protection
- Encryption at rest and in transit
- PII data masking
- Audit logging for all operations
- GDPR compliance features

## Monitoring & Observability

### Health Checks
- Service health endpoint: `/actuator/health`
- Database connectivity checks
- External service dependencies
- Kafka connectivity

### Metrics
- Prometheus metrics endpoint: `/actuator/prometheus`
- Custom business metrics
- Performance monitoring
- Error rate tracking

### Logging
- Structured JSON logging
- Correlation IDs for request tracing
- Audit logs for compliance
- Error tracking and alerting

## Deployment

### Docker Support
```bash
# Build the service
docker build -t treasury-service:latest .

# Run with Docker Compose
docker-compose up -d
```

### Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: treasury-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: treasury-service
  template:
    metadata:
      labels:
        app: treasury-service
    spec:
      containers:
      - name: treasury-service
        image: treasury-service:latest
        ports:
        - containerPort: 8085
```

## Development

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 13+
- Kafka 2.8+
- Docker (optional)

### Running Locally
```bash
# Start dependencies
docker-compose up -d postgres kafka

# Run the service
mvn spring-boot:run -Dspring.profiles.active=enhanced
```

### Testing
```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify

# Run with coverage
mvn jacoco:report
```

## API Documentation

### OpenAPI/Swagger
- Swagger UI: `http://localhost:8085/swagger-ui.html`
- OpenAPI spec: `http://localhost:8085/v3/api-docs`

### Postman Collection
A comprehensive Postman collection is available for testing all endpoints.

## Support

### Documentation
- API Documentation: Available via Swagger UI
- Architecture Guide: See `/docs/architecture.md`
- Deployment Guide: See `/docs/deployment.md`

### Contact
- Development Team: treasury-dev@xypay.com
- Support: treasury-support@xypay.com
- Documentation: treasury-docs@xypay.com

## License

This service is part of the XyPay financial platform and is proprietary software.
