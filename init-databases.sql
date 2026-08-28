-- Runs automatically when the MySQL container starts for the first time.
-- Each microservice gets its own database - this is the "database per service"
-- pattern, a core microservices principle: no service reaches into another
-- service's tables directly.

CREATE DATABASE IF NOT EXISTS order_db;
CREATE DATABASE IF NOT EXISTS inventory_db;
CREATE DATABASE IF NOT EXISTS auth_db;
