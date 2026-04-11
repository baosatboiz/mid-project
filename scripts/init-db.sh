#!/bin/bash
set -e

# This script runs only when the Postgres data directory is initialized.
# It creates the service-specific databases used by the application.

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
  CREATE DATABASE IF NOT EXISTS identity_db;
  CREATE DATABASE IF NOT EXISTS product_db;
  CREATE DATABASE IF NOT EXISTS payment_db;
EOSQL
