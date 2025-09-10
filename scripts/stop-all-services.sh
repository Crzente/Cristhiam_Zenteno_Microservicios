#!/bin/bash

# Script para detener todos los microservicios

echo "🛑 Deteniendo Microservicios Transaccional..."

# Función para detener un servicio
stop_service() {
    local service_name=$1
    local pid_file="logs/$service_name.pid"
    
    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        if ps -p $pid > /dev/null 2>&1; then
            echo "🔄 Deteniendo $service_name (PID: $pid)..."
            kill $pid
            sleep 2
            
            # Verificar si el proceso aún está corriendo
            if ps -p $pid > /dev/null 2>&1; then
                echo "⚠️  Forzando detención de $service_name..."
                kill -9 $pid
            fi
            
            echo "✅ $service_name detenido"
        else
            echo "ℹ️  $service_name ya estaba detenido"
        fi
        rm -f "$pid_file"
    else
        echo "ℹ️  No se encontró PID file para $service_name"
    fi
}

# Detener servicios en orden inverso
echo "🔄 Deteniendo servicios..."

stop_service "Accounting Service"
stop_service "Sales Service"
stop_service "Warehouse Service"
stop_service "API Gateway"
stop_service "Service Discovery"

echo ""
echo "🧹 Limpiando archivos temporales..."
rm -rf logs/*.pid

echo ""
echo "✅ Todos los microservicios han sido detenidos!"
echo ""
echo "💡 Para verificar que no hay procesos corriendo:"
echo "lsof -i :8761,8080,8081,8082,8083"
echo ""
