# Device Simulator - Configuration Guide

## Overview
This simulator generates realistic energy consumption data for IoT devices and sends it to RabbitMQ.

## Configuration

### Method 1: Using config.properties (Recommended for Testing)

Edit `config.properties` file:

```properties
# Set your device ID (UUID format)
device.id=550e8400-e29b-41d4-a716-446655440000

# Simulation interval (milliseconds)
simulation.interval=10000

# Base load (kWh)
simulation.base.load=0.75
```

### Method 2: Using Environment Variables (Recommended for Docker)

Set environment variable in `docker-compose.yml`:

```yaml
device-simulator:
  environment:
    - DEVICE_ID=550e8400-e29b-41d4-a716-446655440000
```

### Method 3: Multiple Simulators for Different Devices

To test multiple devices, create multiple simulator instances:

```yaml
device-simulator-1:
  build: ./DeviceSimulator
  environment:
    - DEVICE_ID=device-uuid-1
    - RABBITMQ_HOST=rabbitmq

device-simulator-2:
  build: ./DeviceSimulator
  environment:
    - DEVICE_ID=device-uuid-2
    - RABBITMQ_HOST=rabbitmq
```

## Configuration Priority

1. **Environment Variables** (highest priority)
2. **config.properties file**
3. **Default values / Random UUID** (lowest priority)

## Running Locally

```bash
# Edit config.properties first
java -jar target/device-simulator-1.0.0-jar-with-dependencies.jar
```

Or with environment variable:

```bash
export DEVICE_ID=your-device-uuid
java -jar target/device-simulator-1.0.0-jar-with-dependencies.jar
```

## Configuration Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `device.id` | UUID of the device to simulate | Random UUID |
| `simulation.interval` | Time between measurements (ms) | 10000 (10 sec) |
| `simulation.base.load` | Base energy consumption (kWh) | 0.75 |
| `rabbitmq.host` | RabbitMQ hostname | localhost |
| `rabbitmq.port` | RabbitMQ port | 5672 |
| `rabbitmq.user` | RabbitMQ username | admin |
| `rabbitmq.pass` | RabbitMQ password | admin123 |

## Testing Steps

1. **Get a Device ID** from your system (create a device via Admin Dashboard)
2. **Edit config.properties** and set the `device.id`
3. **Rebuild and restart** the simulator:
   ```bash
   docker-compose up --build -d device-simulator
   ```
4. **Check logs** to verify it's sending data:
   ```bash
   docker logs -f device-simulator
   ```
5. **View data** in the Monitoring Dashboard

## Example Output

```
╔════════════════════════════════════════════╗
║   Device Data Simulator - Energy Meter    ║
╚════════════════════════════════════════════╝

📋 Device ID loaded from CONFIG FILE
✅ Using Device ID: 550e8400-e29b-41d4-a716-446655440000

🔗 Connecting to RabbitMQ at: rabbitmq
✅ Connected to RabbitMQ
📊 Starting simulation (measurements every 10 minutes)...
⚙️  Simulation interval: 10 seconds
⚙️  Base load: 0.75 kWh
─────────────────────────────────────────────

[1] 19:30:15 | Device: 550e8400... | Consumption: 0.823 kWh
[2] 19:30:25 | Device: 550e8400... | Consumption: 0.791 kWh
```
