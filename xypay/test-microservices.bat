@echo off
echo Testing XyPay Microservices
echo ============================

echo.
echo Testing Service Health Endpoints...
echo -----------------------------------

echo Testing Customer Service...
curl -s http://localhost:8082/api/v1/customers/health
echo.

echo Testing Account Service...
curl -s http://localhost:8083/api/v1/accounts/health
echo.

echo Testing Transaction Service...
curl -s http://localhost:8084/api/v1/transactions/health
echo.

echo Testing Treasury Service...
curl -s http://localhost:8085/api/v1/treasury/health
echo.

echo Testing Notification Service...
curl -s http://localhost:8086/api/v1/notifications/health
echo.

echo Testing Analytics Service...
curl -s http://localhost:8087/api/v1/analytics/health
echo.

echo Testing Tenant Service...
curl -s http://localhost:8088/api/v1/tenants/health
echo.

echo.
echo Testing API Gateway Routes...
echo -----------------------------

echo Testing Customer Service via Gateway...
curl -s http://localhost:8080/api/v1/customers/health
echo.

echo Testing Account Service via Gateway...
curl -s http://localhost:8080/api/v1/accounts/health
echo.

echo Testing Transaction Service via Gateway...
curl -s http://localhost:8080/api/v1/transactions/health
echo.

echo Testing Treasury Service via Gateway...
curl -s http://localhost:8080/api/v1/treasury/health
echo.

echo Testing Notification Service via Gateway...
curl -s http://localhost:8080/api/v1/notifications/health
echo.

echo Testing Analytics Service via Gateway...
curl -s http://localhost:8080/api/v1/analytics/health
echo.

echo Testing Tenant Service via Gateway...
curl -s http://localhost:8080/api/v1/tenants/health
echo.

echo.
echo Testing Eureka Service Discovery...
echo ----------------------------------
curl -s http://localhost:8761/eureka/apps
echo.

echo.
echo Testing Sample API Calls...
echo --------------------------

echo Creating a test customer...
curl -X POST http://localhost:8080/api/v1/customers/onboard ^
  -H "Content-Type: application/x-www-form-urlencoded" ^
  -d "name=Test Customer&legalId=123456789&kycStatus=PENDING"
echo.

echo.
echo All tests completed!
echo Check the responses above for any errors.
echo.
pause