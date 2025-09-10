# 🚀 Instrucciones de Ejecución - Microservicios Transaccional

## 📋 Prerrequisitos

1. **Java 17** instalado
2. **Maven 3.6+** instalado
3. **Docker** y **Docker Compose** instalados
4. **Git** instalado

## 🗄️ Configuración de Bases de Datos

### Opción 1: Usar Docker (Recomendado)

```bash
# 1. Configurar bases de datos con Docker
cd microservices-transaccional
./scripts/setup-databases.sh
```

### Opción 2: Configuración Manual

#### MySQL (Warehouse)
```bash
docker run --name mysql-warehouse -e MYSQL_ROOT_PASSWORD=123456 -p 13306:3306 -d mysql:9
```

#### PostgreSQL (Sales & Accounting)
```bash
docker run --name postgres-db -e POSTGRES_PASSWORD=123456 -p 15432:5432 -d postgres:15
```

## 🚀 Ejecución de Microservicios

### Orden de Inicio

**IMPORTANTE**: Los servicios deben iniciarse en este orden específico:

1. **Service Discovery** (Puerto 8761)
2. **API Gateway** (Puerto 8080)
3. **Warehouse Service** (Puerto 8081)
4. **Sales Service** (Puerto 8082)
5. **Accounting Service** (Puerto 8083)

### Opción 1: Script Automático (Recomendado)

```bash
# Iniciar todos los servicios automáticamente
./scripts/start-all-services.sh
```

### Opción 2: Inicio Manual

```bash
# Terminal 1 - Service Discovery
cd service-discovery
mvn spring-boot:run

# Terminal 2 - API Gateway
cd api-gateway
mvn spring-boot:run

# Terminal 3 - Warehouse Service
cd warehouse-service
mvn spring-boot:run

# Terminal 4 - Sales Service
cd sales-service
mvn spring-boot:run

# Terminal 5 - Accounting Service
cd accounting-service
mvn spring-boot:run
```

## 🧪 Pruebas del Sistema

### Verificar Servicios

```bash
# Verificar que todos los servicios estén corriendo
curl http://localhost:8761  # Service Discovery
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # Warehouse
curl http://localhost:8082/actuator/health  # Sales
curl http://localhost:8083/actuator/health  # Accounting
```

### Pruebas de Transacciones

```bash
# Ejecutar pruebas automáticas
./scripts/test-transaction.sh
```

### Pruebas Manuales

#### 1. Ver Productos Disponibles
```bash
curl http://localhost:8080/api/warehouse/products
```

#### 2. Crear una Venta
```bash
curl -X POST "http://localhost:8080/api/sales?productId=1&quantity=2"
```

#### 3. Verificar Stock Actualizado
```bash
curl http://localhost:8080/api/warehouse/products/1
```

#### 4. Ver Entradas Contables
```bash
curl http://localhost:8080/api/accounting/journal
```

#### 5. Probar Venta con Stock Insuficiente
```bash
curl -X POST "http://localhost:8080/api/sales?productId=1&quantity=9999"
```

## 🔧 URLs de Acceso

| Servicio | URL | Descripción |
|----------|-----|-------------|
| Service Discovery | http://localhost:8761 | Eureka Dashboard |
| API Gateway | http://localhost:8080 | Punto de entrada único |
| Warehouse Service | http://localhost:8081 | Gestión de inventarios |
| Sales Service | http://localhost:8082 | Gestión de ventas |
| Accounting Service | http://localhost:8083 | Gestión contable |

## 📊 Endpoints Principales

### API Gateway (Puerto 8080)

#### Warehouse
- `GET /api/warehouse/products` - Listar productos
- `GET /api/warehouse/products/{id}` - Obtener producto
- `POST /api/warehouse/products` - Crear producto
- `PUT /api/warehouse/products/{id}` - Actualizar producto
- `DELETE /api/warehouse/products/{id}` - Eliminar producto

#### Sales
- `GET /api/sales` - Listar ventas
- `GET /api/sales/{id}` - Obtener venta
- `POST /api/sales?productId={id}&quantity={qty}` - Crear venta
- `GET /api/sales/product/{productId}` - Ventas por producto

#### Accounting
- `GET /api/accounting/journal` - Listar entradas contables
- `GET /api/accounting/journal/{id}` - Obtener entrada
- `POST /api/accounting/journal` - Crear entrada contable

## 🛑 Detener Servicios

```bash
# Detener todos los servicios
./scripts/stop-all-services.sh

# O detener manualmente con Ctrl+C en cada terminal
```

## 🔍 Monitoreo y Logs

### Ver Logs
```bash
# Los logs se guardan en el directorio logs/
ls logs/
cat logs/service-discovery.log
cat logs/api-gateway.log
cat logs/warehouse-service.log
cat logs/sales-service.log
cat logs/accounting-service.log
```

### Verificar Procesos
```bash
# Verificar puertos en uso
lsof -i :8761,8080,8081,8082,8083

# Ver procesos Java
ps aux | grep java
```

## 🐛 Solución de Problemas

### Problema: Puerto en uso
```bash
# Encontrar proceso usando el puerto
lsof -i :8080

# Matar proceso
kill -9 <PID>
```

### Problema: Servicio no inicia
1. Verificar que las bases de datos estén corriendo
2. Verificar logs en `logs/`
3. Verificar que no haya conflictos de puertos

### Problema: Transacciones fallan
1. Verificar conectividad entre servicios
2. Verificar que Eureka esté funcionando
3. Revisar logs de cada servicio

## 📝 Notas Importantes

1. **Transacciones Distribuidas**: El sistema implementa el patrón SAGA para manejar transacciones distribuidas
2. **Rollback Automático**: Si una operación falla, se ejecuta automáticamente la compensación
3. **Service Discovery**: Todos los servicios se registran automáticamente en Eureka
4. **API Gateway**: Todas las peticiones pasan por el gateway en el puerto 8080
