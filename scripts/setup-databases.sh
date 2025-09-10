#!/bin/bash

# Script para configurar las bases de datos

echo "🗄️  Configurando Bases de Datos para Microservicios Transaccional..."
echo ""

# Verificar si Docker está corriendo
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker no está corriendo. Por favor, inicia Docker primero."
    exit 1
fi

# Verificar si docker-compose está disponible
if ! command -v docker-compose &> /dev/null; then
    echo "❌ docker-compose no está instalado. Por favor, instala docker-compose."
    exit 1
fi

echo "🐳 Iniciando contenedores de base de datos..."

# Detener contenedores existentes si los hay
docker-compose down

# Iniciar contenedores
docker-compose up -d

echo "⏳ Esperando a que las bases de datos estén listas..."

# Esperar a que MySQL esté listo
echo "🔄 Esperando MySQL (Warehouse)..."
for i in {1..30}; do
    if docker exec mysql-warehouse mysqladmin ping -h localhost --silent; then
        echo "✅ MySQL está listo"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ Timeout esperando MySQL"
        exit 1
    fi
    sleep 2
done

# Esperar a que PostgreSQL esté listo
echo "🔄 Esperando PostgreSQL (Sales & Accounting)..."
for i in {1..30}; do
    if docker exec postgres-db pg_isready -U postgres; then
        echo "✅ PostgreSQL está listo"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ Timeout esperando PostgreSQL"
        exit 1
    fi
    sleep 2
done

echo ""
echo "🎉 Bases de datos configuradas correctamente!"
echo ""
echo "📊 Información de conexión:"
echo "• MySQL (Warehouse): localhost:13306"
echo "  - Usuario: root"
echo "  - Contraseña: 123456"
echo "  - Base de datos: warehouse"
echo ""
echo "• PostgreSQL (Sales & Accounting): localhost:15432"
echo "  - Usuario: postgres"
echo "  - Contraseña: 123456"
echo "  - Bases de datos: sales, accounting"
echo ""
echo "🔍 Para verificar las bases de datos:"
echo "• MySQL: docker exec -it mysql-warehouse mysql -u root -p123456 warehouse"
echo "• PostgreSQL: docker exec -it postgres-db psql -U postgres -d sales"
echo ""
echo "💡 Para detener las bases de datos: docker-compose down"
echo "💡 Para ver logs: docker-compose logs -f"
