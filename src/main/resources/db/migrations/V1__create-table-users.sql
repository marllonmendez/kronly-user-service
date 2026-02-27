CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE tb_users (
    user_id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    user_role VARCHAR(50),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    user_status VARCHAR(50)
);