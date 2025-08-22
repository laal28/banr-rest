-- Create the user
CREATE USER card_api WITH PASSWORD 'card_api';

-- Create the database
CREATE DATABASE card_api;

-- Grant all privileges on the database to the user
GRANT ALL PRIVILEGES ON DATABASE card_api TO card_api;

