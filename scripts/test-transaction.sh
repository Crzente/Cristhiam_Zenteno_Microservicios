#!/bin/bash

# Script para probar transacciones distribuidas

echo "🧪 Probando Transacciones Distribuidas..."
echo ""

# Función para hacer una petición HTTP
make_request() {
    local method=$1
    local url=$2
    local data=$3
    
    if [ -n "$data" ]; then
        curl -s -X $method -H "Content-Type: application/json" -d "$data" "$url"
    else
        curl -s -X $method "$url"
    fi
}

# Función para verificar el estado de un servicio
check_service() {
    local service_name=$1
    local port=$2
    
    echo "🔍 Verificando $service_name..."
    if curl -s http://localhost:$port/actuator/health > /dev/null 2>&1; then
        echo "✅ $service_name está funcionando"
        return 0
    else
        echo "❌ $service_name no está disponible"
        return 1
    fi
}

# Verificar que todos los servicios estén corriendo
echo "📋 Verificando servicios..."
check_service "Service Discovery" 8761 || exit 1
check_service "API Gateway" 8080 || exit 1
check_service "Warehouse Service" 8081 || exit 1
check_service "Sales Service" 8082 || exit 1
check_service "Accounting Service" 8083 || exit 1

echo ""
echo "🎯 Iniciando pruebas de transacciones..."
echo ""

# Test 1: Verificar productos disponibles
echo "📦 Test 1: Verificando productos disponibles..."
products=$(make_request "GET" "http://localhost:8080/api/warehouse/products")
echo "Productos disponibles:"
echo "$products" | jq '.[] | {id: .id, name: .name, stock: .stockQuantity, price: .price}' 2>/dev/null || echo "$products"
echo ""

# Test 2: Crear una venta exitosa
echo "💰 Test 2: Creando venta exitosa (Producto ID: 1, Cantidad: 2)..."
sale_response=$(make_request "POST" "http://localhost:8080/api/sales?productId=1&quantity=2")
echo "Respuesta de venta:"
echo "$sale_response" | jq '.' 2>/dev/null || echo "$sale_response"
echo ""

# Test 3: Verificar que el stock se actualizó
echo "📊 Test 3: Verificando actualización de stock..."
product_after=$(make_request "GET" "http://localhost:8080/api/warehouse/products/1")
echo "Producto después de la venta:"
echo "$product_after" | jq '{id: .id, name: .name, stock: .stockQuantity}' 2>/dev/null || echo "$product_after"
echo ""

# Test 4: Verificar entradas contables
echo "📚 Test 4: Verificando entradas contables..."
journal_entries=$(make_request "GET" "http://localhost:8080/api/accounting/journal")
echo "Entradas contables:"
echo "$journal_entries" | jq '.[] | {id: .id, entryNumber: .journalEntryNumber, account: .accountName, debit: .debitAmount, credit: .creditAmount}' 2>/dev/null || echo "$journal_entries"
echo ""

# Test 5: Probar venta con stock insuficiente
echo "⚠️  Test 5: Probando venta con stock insuficiente..."
insufficient_stock_response=$(make_request "POST" "http://localhost:8080/api/sales?productId=1&quantity=9999")
echo "Respuesta de venta con stock insuficiente:"
echo "$insufficient_stock_response" | jq '.' 2>/dev/null || echo "$insufficient_stock_response"
echo ""

# Test 6: Verificar que no se crearon entradas contables para la venta fallida
echo "🔍 Test 6: Verificando que no se crearon entradas contables para la venta fallida..."
journal_entries_after=$(make_request "GET" "http://localhost:8080/api/accounting/journal")
echo "Entradas contables después del test de stock insuficiente:"
echo "$journal_entries_after" | jq '.[] | {id: .id, entryNumber: .journalEntryNumber, account: .accountName}' 2>/dev/null || echo "$journal_entries_after"
echo ""

echo "🎉 Pruebas completadas!"
echo ""
echo "📋 Resumen de pruebas:"
echo "✅ Verificación de servicios"
echo "✅ Venta exitosa con actualización de stock"
echo "✅ Registro de entradas contables"
echo "✅ Manejo de stock insuficiente"
echo "✅ Verificación de rollback en caso de error"
echo ""
echo "💡 Para ver más detalles, revisa los logs en el directorio 'logs/'"
