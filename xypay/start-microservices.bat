@echo off
echo Starting XyPay Microservices Architecture
echo ==========================================

echo.
echo Step 1: Starting Infrastructure Services...
echo -------------------------------------------

echo Starting PostgreSQL...
start "PostgreSQL" cmd /k "docker run --name xypay-postgres -e POSTGRES_DB=xypay_platform -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=password -p 5432:5432 -d postgres:15"

echo Starting Redis...
start "Redis" cmd /k "docker run --name xypay-redis -p 6379:6379 -d redis:7-alpine"

echo Starting Zookeeper...
start "Zookeeper" cmd /k "docker run --name xypay-zookeeper -e ZOOKEEPER_CLIENT_PORT=2181 -e ZOOKEEPER_TICK_TIME=2000 -p 2181:2181 -d confluentinc/cp-zookeeper:latest"

echo Starting Kafka...
start "Kafka" cmd /k "docker run --name xypay-kafka -e KAFKA_BROKER_ID=1 -e KAFKA_ZOOKEEPER_CONNECT=localhost:2181 -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 -p 9092:9092 -d confluentinc/cp-kafka:latest"

echo.
echo Waiting for infrastructure services to start...
timeout /t 30 /nobreak

echo.
echo Step 2: Building and Starting Microservices...
echo ----------------------------------------------

echo Building shared libraries...
cd xypay\shared-libraries\common-entities
call mvn clean install -DskipTests
cd ..\..\..

echo Building Customer Service...
cd xypay\services\customer-service
call mvn clean package -DskipTests
start "Customer Service" cmd /k "java -jar target\customer-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Account Service...
cd xypay\services\account-service
call mvn clean package -DskipTests
start "Account Service" cmd /k "java -jar target\account-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Transaction Service...
cd xypay\services\transaction-service
call mvn clean package -DskipTests
start "Transaction Service" cmd /k "java -jar target\transaction-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Notification Service...
cd xypay\services\notification-service
call mvn clean package -DskipTests
start "Notification Service" cmd /k "java -jar target\notification-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Treasury Service...
cd xypay\services\treasury-service
call mvn clean package -DskipTests
start "Treasury Service" cmd /k "java -jar target\treasury-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Analytics Service...
cd xypay\services\analytics-service
call mvn clean package -DskipTests
start "Analytics Service" cmd /k "java -jar target\analytics-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Tenant Service...
cd xypay\services\tenant-service
call mvn clean package -DskipTests
start "Tenant Service" cmd /k "java -jar target\tenant-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Payment Service...
cd xypay\services\payment-service
call mvn clean package -DskipTests
start "Payment Service" cmd /k "java -jar target\payment-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Loan Service...
cd xypay\services\loan-service
call mvn clean package -DskipTests
start "Loan Service" cmd /k "java -jar target\loan-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Compliance Service...
cd xypay\services\compliance-service
call mvn clean package -DskipTests
start "Compliance Service" cmd /k "java -jar target\compliance-service-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building Eureka Server...
cd xypay\services\eureka-server
call mvn clean package -DskipTests
start "Eureka Server" cmd /k "java -jar target\eureka-server-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo Building API Gateway...
cd xypay\services\api-gateway
call mvn clean package -DskipTests
start "API Gateway" cmd /k "java -jar target\api-gateway-0.0.1-SNAPSHOT.jar"
cd ..\..\..

echo.
echo Step 3: Service URLs and Health Checks...
echo ----------------------------------------
echo.
echo Eureka Dashboard: http://localhost:8761
echo API Gateway: http://localhost:8080
echo Customer Service: http://localhost:8082
echo Account Service: http://localhost:8083
echo Transaction Service: http://localhost:8084
echo Treasury Service: http://localhost:8085
echo Notification Service: http://localhost:8086
echo Analytics Service: http://localhost:8087
echo Tenant Service: http://localhost:8088
echo Payment Service: http://localhost:8089
echo Loan Service: http://localhost:8090
echo Compliance Service: http://localhost:8091
echo.
echo Health Check URLs:
echo - Customer Service: http://localhost:8082/api/v1/customers/health
echo - Account Service: http://localhost:8083/api/v1/accounts/health
echo - Transaction Service: http://localhost:8084/api/v1/transactions/health
echo - Treasury Service: http://localhost:8085/api/v1/treasury/health
echo - Notification Service: http://localhost:8086/api/v1/notifications/health
echo - Analytics Service: http://localhost:8087/api/v1/analytics/health
echo - Tenant Service: http://localhost:8088/api/v1/tenants/health
echo - Payment Service: http://localhost:8089/api/v1/payments/health
echo - Loan Service: http://localhost:8090/api/v1/loans/health
echo - Compliance Service: http://localhost:8091/api/v1/compliance/health
echo.
echo All services are starting up. Please wait for all services to be ready.
echo Check the Eureka dashboard to see service registrations.
echo.
pause
