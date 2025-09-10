#!/bin/bash

# Script para iniciar todos los microservicios
# Asegúrate de tener las bases de datos corriendo antes de ejecutar este script

echo "🚀 Iniciando Microservicios Transaccional..."

# Función para verificar si un puerto está en uso
check_port() {
    if lsof -Pi :$1 -sTCP:LISTEN -t >/dev/null ; then
        echo "❌ Puerto $1 ya está en uso"
        return 1
    else
        echo "✅ Puerto $1 disponible"
        return 0
    fi
}

# Verificar puertos
echo "🔍 Verificando puertos..."
check_port 8761 || exit 1  # Service Discovery
check_port 8080 || exit 1  # API Gateway
check_port 8081 || exit 1  # Warehouse Service
check_port 8082 || exit 1  # Sales Service
check_port 8083 || exit 1  # Accounting Service

echo ""
echo "📋 Orden de inicio:"
echo "1. Service Discovery (Eureka) - Puerto 8761"
echo "2. API Gateway - Puerto 8080"
echo "3. Warehouse Service - Puerto 8081"
echo "4. Sales Service - Puerto 8082"
echo "5. Accounting Service - Puerto 8083"
echo ""

# Función para iniciar un servicio
start_service() {
    local service_name=$1
    local port=$2
    local directory=$3
    
    echo "🔄 Iniciando $service_name en puerto $port..."
    cd $directory
    
    # Iniciar en background
    mvn spring-boot:run > ../logs/$service_name.log 2>&1 &
    local pid=$!
    echo $pid > ../logs/$service_name.pid
    
    # Esperar a que el servicio esté listo
    echo "⏳ Esperando a que $service_name esté listo..."
    for i in {1..30}; do
        if curl -s http://localhost:$port/actuator/health > /dev/null 2>&1; then
            echo "✅ $service_name iniciado correctamente (PID: $pid)"
            break
        fi
        if [ $i -eq 30 ]; then
            echo "❌ Timeout esperando $service_name"
            return 1
        fi
        sleep 2
    done
    
    cd ..
    return 0
}

# Crear directorio de logs
mkdir -p logs

# 1. Service Discovery
start_service "Service Discovery" 8761 "service-discovery"
sleep 5

# 2. API Gateway
start_service "API Gateway" 8080 "api-gateway"
sleep 5

# 3. Warehouse Service
start_service "Warehouse Service" 8081 "warehouse-service"
sleep 5

# 4. Sales Service
start_service "Sales Service" 8082 "sales-service"
sleep 5

# 5. Accounting Service
start_service "Accounting Service" 8083 "accounting-service"
sleep 5

echo ""
echo "🎉 Todos los microservicios han sido iniciados!"
echo ""
echo "📊 URLs de acceso:"
echo "• Service Discovery: http://localhost:8761"
echo "• API Gateway: http://localhost:8080"
echo "• Warehouse Service: http://localhost:8081"
echo "• Sales Service: http://localhost:8082"
echo "• Accounting Service: http://localhost:8083"
echo ""
echo "📝 Logs disponibles en el directorio 'logs/'"
echo ""
echo "🧪 Para probar el sistema:"
echo "curl -X POST http://localhost:8080/api/sales?productId=1&quantity=2"
echo ""
