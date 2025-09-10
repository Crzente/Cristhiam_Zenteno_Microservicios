# Microservicios Transaccional

Este proyecto migra el monolito transaccional a una arquitectura de microservicios.

## Arquitectura

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   API Gateway   │    │ Service Discovery│    │   Warehouse     │
│                 │    │     (Eureka)     │    │   (MySQL)       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │                       │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│     Sales       │    │   Accounting    │    │   SAGA Pattern  │
│  (PostgreSQL)   │    │  (PostgreSQL)   │    │   (Orchestrator)│
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## Microservicios

1. **service-discovery** - Eureka Server para registro de servicios
2. **api-gateway** - Spring Cloud Gateway para enrutamiento
3. **warehouse-service** - Gestión de inventarios (MySQL)
4. **sales-service** - Gestión de ventas (PostgreSQL)
5. **accounting-service** - Gestión contable (PostgreSQL)

## Configuración de Bases de Datos

### Warehouse (MySQL)
```properties
spring.datasource.warehouse.jdbc-url=jdbc:mysql://localhost:13306/warehouse
spring.datasource.warehouse.username=root
spring.datasource.warehouse.password=123456
spring.datasource.warehouse.driver-class-name=com.mysql.cj.jdbc.Driver
```

### Sales (PostgreSQL)
```properties
spring.datasource.sales.jdbc-url=jdbc:postgresql://localhost:15432/sales
spring.datasource.sales.username=postgres
spring.datasource.sales.password=123456
spring.datasource.sales.driver-class-name=org.postgresql.Driver
```

### Accounting (PostgreSQL)
```properties
spring.datasource.accounting.jdbc-url=jdbc:postgresql://localhost:15432/accounting
spring.datasource.accounting.username=postgres
spring.datasource.accounting.password=123456
spring.datasource.accounting.driver-class-name=org.postgresql.Driver
```

## Orden de Ejecución

1. **Service Discovery** (Puerto 8761)
2. **API Gateway** (Puerto 8080)
3. **Warehouse Service** (Puerto 8081)
4. **Sales Service** (Puerto 8082)
5. **Accounting Service** (Puerto 8083)

## Transacciones Distribuidas

Se implementa el patrón SAGA para manejar transacciones distribuidas:
- **Orquestador SAGA** coordina las transacciones
- **Compensación** automática en caso de fallos
- **Rollback** de operaciones cuando ocurren errores

## Comandos de Ejecución

```bash
# 1. Service Discovery
cd service-discovery && mvn spring-boot:run

# 2. API Gateway
cd api-gateway && mvn spring-boot:run

# 3. Warehouse Service
cd warehouse-service && mvn spring-boot:run

# 4. Sales Service
cd sales-service && mvn spring-boot:run

# 5. Accounting Service
cd accounting-service && mvn spring-boot:run
```

## Endpoints

- **API Gateway**: http://localhost:8080
- **Service Discovery**: http://localhost:8761
- **Warehouse Service**: http://localhost:8081
- **Sales Service**: http://localhost:8082
- **Accounting Service**: http://localhost:8083

## Pruebas

### Crear una Venta
```bash
curl -X POST http://localhost:8080/api/sales \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### Verificar Stock
```bash
curl http://localhost:8080/api/warehouse/products/1
```

### Ver Entradas Contables
```bash
curl http://localhost:8080/api/accounting/journal
```
