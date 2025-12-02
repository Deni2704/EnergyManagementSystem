# Energy Management System

A microservices-based system for monitoring and managing smart energy metering devices.

## Project Overview

This system allows authenticated users to monitor energy consumption from smart metering devices in real-time. The architecture uses microservices, message-oriented middleware (RabbitMQ), and a device simulator to generate realistic consumption data.

## Architecture

The system consists of the following components:

### Microservices

- **Authentication Service** (Port 8081) - Handles user authentication and JWT token generation
- **User Management Service** (Port 8082) - Manages user CRUD operations
- **Device Management Service** (Port 8083) - Manages smart devices
- **Monitoring Service** (Port 8080) - Processes device data and calculates hourly consumption

### Infrastructure

- **Traefik** - Reverse proxy and API gateway
- **RabbitMQ** - Message broker for asynchronous communication
- **MySQL** - Four separate databases (one per microservice)
- **React Frontend** - User interface
- **Device Simulator** - Generates synthetic energy consumption data

## Key Features

### Assignment 2 Implementation

- Device simulator generates measurements every 10 minutes
- RabbitMQ handles message queuing between components
- Monitoring service calculates hourly energy consumption
- Event-based synchronization for users and devices across microservices
- Line chart visualization of daily energy consumption

### Additional Features

- JWT-based authentication
- Role-based access control (Admin/User)
- Real-time energy monitoring dashboard
- Historical data visualization
- Docker containerization

## Technology Stack

- Java 17
- Spring Boot
- MySQL
- RabbitMQ
- JWT Authentication
- React
- Docker & Docker Compose
- Traefik (Reverse Proxy)
- Nginx

4. Access the application:
   - http://localhost
   - RabbitMQ Management: http://localhost:15672 (admin/admin123)
   - Traefik Dashboard: http://localhost:8080

### Stopping the Application

```bash
docker-compose down
```

## Project Structure

```
.
├── AuthenticationMicroservice/    # Authentication service
├── UserMicroservice/              # User management service
├── DeviceMicroservice/            # Device management service
├── MonitoringMicroservice/        # Monitoring and data processing service
├── DeviceSimulator/               # Device data simulator
├── react-demo/                    # React frontend
├── docker-compose.yml             # Docker orchestration
└── traefik.yml                    # Traefik configuration
```

## Device Simulator Configuration

The device simulator can be configured via `DeviceSimulator/config.properties`:

```properties
device.id=your-device-uuid
simulation.interval=10000
simulation.base.load=0.75
```

For production use, set `simulation.interval=600000` (10 minutes).

## API Endpoints

### Authentication Service (8081)

- POST `/auth/login` - User login
- POST `/auth/register` - User registration

### User Management (8082)

- GET `/people` - List all users (Admin only)
- POST `/people` - Create user (Admin only)
- PUT `/people/{id}` - Update user
- DELETE `/people/{id}` - Delete user (Admin only)

### Device Management (8083)

- GET `/device` - List devices
- POST `/device` - Create device
- PUT `/device/{id}` - Update device
- DELETE `/device/{id}` - Delete device

### Monitoring Service (8084)

- GET `/api/monitoring/daily/{deviceId}?date=YYYY-MM-DD` - Get daily consumption

## RabbitMQ Configuration

The system uses RabbitMQ as a message broker for asynchronous communication between microservices.

### Exchanges and Queues

**1. Synchronization Exchange (`sync-exchange`)**

- Type: Topic Exchange
- Purpose: Distributes synchronization events between microservices
- Routing Keys:
  - `sync.user.created` - User creation events
  - `sync.user.deleted` - User deletion events
  - `sync.device.created` - Device creation events

**2. Device Data Exchange (`device-data-exchange`)**

- Type: Topic Exchange
- Purpose: Routes device measurements from simulator to monitoring service
- Routing Key: `device.data.measurement`

### Queue Structure

```
sync-exchange
├── device-user-sync-queue → DeviceMicroservice
├── monitoring-user-sync-queue → MonitoringMicroservice
└── monitoring-device-sync-queue → MonitoringMicroservice

device-data-exchange
└── device-data-queue → MonitoringMicroservice
```

### How It Works

**User Synchronization Flow:**

1. User Management Service creates a new user
2. Publishes `UserSyncMessage` to `sync-exchange` with routing key `sync.user.created`
3. RabbitMQ routes the message to both `device-user-sync-queue` and `monitoring-user-sync-queue`
4. Device and Monitoring services consume the message and save the user ID locally

**Device Synchronization Flow:**

1. Device Management Service creates a new device
2. Publishes `DeviceSyncMessage` to `sync-exchange` with routing key `sync.device.created`
3. RabbitMQ routes the message to `monitoring-device-sync-queue`
4. Monitoring service consumes the message and saves device information locally

**Device Data Flow:**

1. Device Simulator generates measurement every 10 minutes
2. Publishes `DeviceDataMessage` to `device-data-exchange` with routing key `device.data.measurement`
3. RabbitMQ routes the message to `device-data-queue`
4. Monitoring service consumes the message, saves it, and calculates hourly aggregations

### Configuration

Each microservice configures RabbitMQ through Spring Boot properties:

```properties
spring.rabbitmq.host=rabbitmq
spring.rabbitmq.port=5672
spring.rabbitmq.username=admin
spring.rabbitmq.password=admin123
```

Exchanges, queues, and bindings are declared programmatically in `RabbitMQConfig.java` classes using Spring AMQP.

## Database Schema

Each microservice has its own database:

- `auth-db` - User credentials
- `user-db` - User information
- `device-db` - Device information and synced users
- `monitoring-db` - Device measurements, hourly consumption, synced users and devices

## Assignment Requirements

This project fulfills the requirements for Assignment 2:

- Monitoring Microservice with message consumer
- Device Data Simulator (Producer) generating data every 10 minutes
- RabbitMQ as Message Broker
- Hourly energy consumption calculation and storage
- User synchronization across microservices
- Device synchronization to Monitoring service
- Client visualization with line charts for daily consumption
- Docker deployment with reverse proxy
- Deployment diagram included
