# Antigravity Research Station — Mombasa Distribution Branch

Welcome to the **Mombasa Branch** of the Antigravity Drink Distribution System. This project features a high-fidelity, industrial-scientific web interface synchronized with a Java RMI backend.

## Project Structure
- `clients/` - Mombasa client and base logic.
- `services/` - Data-access layers and the Antigravity Web Bridge.
- `models/` - Shared data objects (Drink, Stock, Order, Customer).
- `rmi/` - RMI Interface definitions.
- `database/` - JDBC connection pooler.
- `mombasa_branch_interface.html` - The cinematic web dashboard.

## Prerequisites
- Java JDK 17+
- MySQL Server (with `drink_distribution` database)
- `mysql-connector-j-9.6.0.jar` (included)

## How to Run

### 1. Configure Database
  - Ensure MySQL is running.
  - Run the following command to initialize the project database:
    ```bash
    mysql -u root -p < database/schema.sql
    ```
  - Verify credentials in `database/DBConnection.java`.

### 2. Compile the Project
```bash
make compile
```

### 2. Start the Nairobi HQ Server
Ensure your MySQL database is running and configured in `DBConnection.java`.
```bash
make server
```

### 3. Launch the Mombasa Branch
This will start the console client and the **Antigravity Web Interface**.
```bash
make client
```

### 4. Access the Dashboard
Open your browser and navigate to:
**http://localhost:8080/**

## Features
- **Cinematic UI**: Dark, industrial-scientific aesthetic with glassmorphism.
- **RMI Synchronization**: Real-time order reporting to Nairobi HQ.
- **Authorized Restocking**: Multi-step wizard and HQ-gated supply requests.
- **Regional Reports**: Secure data uplink to aggregated East Africa logistics.
