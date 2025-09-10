-- Script de inicialización para PostgreSQL (Sales y Accounting)

-- Crear base de datos de ventas
CREATE DATABASE sales;
\c sales;

-- Crear tabla Sale con referencia a productos
CREATE TABLE IF NOT EXISTS Sale (
    id SERIAL PRIMARY KEY,
    sale_number VARCHAR(20) UNIQUE NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    total_amount DECIMAL(12,2),
    discount_percentage DECIMAL(5,2) DEFAULT 0.00 CHECK (discount_percentage >= 0 AND discount_percentage <= 100),
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    final_amount DECIMAL(12,2) GENERATED ALWAYS AS (total_amount - discount_amount) STORED,
    sale_date DATE NOT NULL DEFAULT CURRENT_DATE,
    customer_id INT,
    customer_name VARCHAR(255),
    salesperson VARCHAR(100),
    payment_method VARCHAR(50) DEFAULT 'cash',
    payment_status VARCHAR(20) DEFAULT 'pending' CHECK (payment_status IN ('pending', 'paid', 'partial', 'cancelled')),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crear índices para optimizar consultas
CREATE INDEX IF NOT EXISTS idx_sale_product_id ON Sale(product_id);
CREATE INDEX IF NOT EXISTS idx_sale_date ON Sale(sale_date);
CREATE INDEX IF NOT EXISTS idx_sale_customer_id ON Sale(customer_id);
CREATE INDEX IF NOT EXISTS idx_sale_payment_status ON Sale(payment_status);
CREATE INDEX IF NOT EXISTS idx_sale_number ON Sale(sale_number);

-- Crear trigger para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_sale_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

DROP TRIGGER IF EXISTS update_sale_updated_at ON Sale;
CREATE TRIGGER update_sale_updated_at 
    BEFORE UPDATE ON Sale 
    FOR EACH ROW 
    EXECUTE FUNCTION update_sale_updated_at();

-- Crear base de datos de contabilidad
CREATE DATABASE accounting;
\c accounting;

-- Crear tabla JOURNAL para registro de diario contable
CREATE TABLE IF NOT EXISTS JOURNAL (
    id SERIAL PRIMARY KEY,
    journal_entry_number VARCHAR(20) UNIQUE NOT NULL,
    transaction_date DATE NOT NULL,
    posting_date DATE DEFAULT CURRENT_DATE,
    account_code VARCHAR(20) NOT NULL,
    account_name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    reference_number VARCHAR(50),
    debit_amount DECIMAL(15,2) DEFAULT 0.00,
    credit_amount DECIMAL(15,2) DEFAULT 0.00,
    balance_type CHAR(1) CHECK (balance_type IN ('D', 'C')),
    department VARCHAR(100),
    cost_center VARCHAR(50),
    project_code VARCHAR(50),
    currency_code CHAR(3) DEFAULT 'USD',
    exchange_rate DECIMAL(10,6) DEFAULT 1.000000,
    source_document VARCHAR(100),
    created_by VARCHAR(100) NOT NULL,
    approved_by VARCHAR(100),
    approval_date TIMESTAMP,
    status VARCHAR(20) DEFAULT 'draft' CHECK (status IN ('draft', 'posted', 'reversed')),
    reversed_by_entry VARCHAR(20),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crear índices para mejorar el rendimiento
CREATE INDEX IF NOT EXISTS idx_journal_transaction_date ON JOURNAL(transaction_date);
CREATE INDEX IF NOT EXISTS idx_journal_account_code ON JOURNAL(account_code);
CREATE INDEX IF NOT EXISTS idx_journal_entry_number ON JOURNAL(journal_entry_number);
CREATE INDEX IF NOT EXISTS idx_journal_status ON JOURNAL(status);
CREATE INDEX IF NOT EXISTS idx_journal_posting_date ON JOURNAL(posting_date);

-- Crear trigger para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

DROP TRIGGER IF EXISTS update_journal_updated_at ON JOURNAL;
CREATE TRIGGER update_journal_updated_at 
    BEFORE UPDATE ON JOURNAL 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- Constraint para asegurar que cada entrada tenga débito O crédito (no ambos cero)
ALTER TABLE JOURNAL ADD CONSTRAINT IF NOT EXISTS chk_debit_or_credit 
    CHECK (debit_amount > 0 OR credit_amount > 0);

-- Constraint para asegurar que no se tenga débito Y crédito al mismo tiempo
ALTER TABLE JOURNAL ADD CONSTRAINT IF NOT EXISTS chk_not_both_debit_credit 
    CHECK (NOT (debit_amount > 0 AND credit_amount > 0));

-- Función trigger que valida montos y falla con 0.99 (para pruebas de transaccionalidad)
CREATE OR REPLACE FUNCTION validate_journal_amounts()
RETURNS TRIGGER AS $$
BEGIN
    -- Verificar si debit_amount es exactamente 0.99
    IF NEW.debit_amount = 0.99 THEN
        RAISE EXCEPTION 'TRANSACTION_TEST_ERROR: debit_amount no puede ser 0.99 - Prueba de transaccionalidad'
            USING ERRCODE = 'P0001', 
                  DETAIL = 'Valor de prueba 0.99 detectado en debit_amount',
                  HINT = 'Use cualquier valor diferente a 0.99 para debit_amount';
    END IF;
    
    -- Verificar si credit_amount es exactamente 0.99
    IF NEW.credit_amount = 0.99 THEN
        RAISE EXCEPTION 'TRANSACTION_TEST_ERROR: credit_amount no puede ser 0.99 - Prueba de transaccionalidad'
            USING ERRCODE = 'P0001',
                  DETAIL = 'Valor de prueba 0.99 detectado en credit_amount',
                  HINT = 'Use cualquier valor diferente a 0.99 para credit_amount';
    END IF;
    
    -- Si todo está bien, permitir la operación
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Crear trigger para INSERT
DROP TRIGGER IF EXISTS trg_validate_journal_amounts_insert ON JOURNAL;
CREATE TRIGGER trg_validate_journal_amounts_insert
    BEFORE INSERT ON JOURNAL
    FOR EACH ROW
    EXECUTE FUNCTION validate_journal_amounts();

-- Crear trigger para UPDATE
DROP TRIGGER IF EXISTS trg_validate_journal_amounts_update ON JOURNAL;
CREATE TRIGGER trg_validate_journal_amounts_update
    BEFORE UPDATE ON JOURNAL
    FOR EACH ROW
    EXECUTE FUNCTION validate_journal_amounts();
