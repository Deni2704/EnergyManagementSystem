package com.example.simulator;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
public class DeviceSimulator {

    private static final String EXCHANGE_NAME = "device-data-exchange";
    private static final String ROUTING_KEY = "device.data.measurement";
    private static final Gson gson = new Gson();
    private static final Random random = new Random();

    public static void main(String[] args) {
        Properties config = loadConfiguration();
        ConnectionFactory factory = new ConnectionFactory();
        String rabbitHost = System.getenv().getOrDefault("RABBITMQ_HOST",
                config.getProperty("rabbitmq.host", "localhost"));
        int rabbitPort = Integer.parseInt(System.getenv().getOrDefault("RABBITMQ_PORT",
                config.getProperty("rabbitmq.port", "5672")));
        String rabbitUser = System.getenv().getOrDefault("RABBITMQ_USER",
                config.getProperty("rabbitmq.user", "admin"));
        String rabbitPass = System.getenv().getOrDefault("RABBITMQ_PASS",
                config.getProperty("rabbitmq.pass", "admin123"));
        int simulationInterval = Integer.parseInt(config.getProperty("simulation.interval", "10000"));
        factory.setHost(rabbitHost);
        factory.setPort(rabbitPort);
        factory.setUsername(rabbitUser);
        factory.setPassword(rabbitPass);

        System.out.println("Connecting to RabbitMQ at: " + rabbitHost);

        try (Connection connection = factory.newConnection()) {

            System.out.println("Connected to RabbitMQ");
            System.out.println("Starting simulation for MULTIPLE devices...");
            System.out.println("Press Ctrl+C to stop");
            System.out.println();

            // Device 1 ID
            String deviceId1Str = System.getenv("DEVICE_ID"); // Environment first
            if (deviceId1Str == null || deviceId1Str.isEmpty()) {
                deviceId1Str = config.getProperty("device.id", ""); // Then config file
            }
            UUID deviceId1 = deviceId1Str.isEmpty() ? UUID.randomUUID() : UUID.fromString(deviceId1Str);
            double baseLoad1 = Double.parseDouble(config.getProperty("simulation.base.load", "0.75"));

            System.out.println("Device 1 ID: " + deviceId1 + " | Base Load: " + baseLoad1 + " kWh");


            // Device 2 ID
            String deviceId2Str = config.getProperty("device.id.secondary", "");
            UUID deviceId2 = deviceId2Str.isEmpty() ? UUID.randomUUID() : UUID.fromString(deviceId2Str);
            double baseLoad2 = Double.parseDouble(config.getProperty("simulation.base.load.secondary", "1.25"));

            System.out.println("Device 2 (Secondary) ID: " + deviceId2 + " | Base Load: " + baseLoad2 + " kWh");



            new Thread(() -> {
                try {
                    // Each thread needs its own channel
                    Channel channel = connection.createChannel();
                    channel.exchangeDeclare(EXCHANGE_NAME, "topic", true);
                    startSimulation(channel, deviceId1, baseLoad1, simulationInterval);
                } catch (Exception e) {
                    System.err.println(" Error in Device 1 thread: " + e.getMessage());
                }
            }).start();

            new Thread(() -> {
                try {
                    // Each thread needs its own channel
                    Channel channel = connection.createChannel();
                    channel.exchangeDeclare(EXCHANGE_NAME, "topic", true);
                    startSimulation(channel, deviceId2, baseLoad2, simulationInterval);
                } catch (Exception e) {
                    System.err.println("Error in Device 2 thread: " + e.getMessage());
                }
            }).start();

            while (true) {
                Thread.sleep(1000);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private static void startSimulation(Channel channel, UUID deviceId, double baseLoad, int simulationInterval) throws InterruptedException, java.io.IOException {
        int measurementCount = 0;

        while (true) {
            LocalDateTime timestamp = LocalDateTime.now();

            double consumption = calculateConsumption(baseLoad, timestamp);

            DeviceDataMessage message = new DeviceDataMessage(
                    timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    deviceId.toString(),
                    consumption
            );

            String jsonMessage = gson.toJson(message);

            channel.basicPublish(EXCHANGE_NAME, ROUTING_KEY, null, jsonMessage.getBytes());

            measurementCount++;
            System.out.printf("[%d] %s | Device: %s | Consumption: %.3f kWh (Base %.2f)%n",
                    measurementCount,
                    timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                    deviceId.toString().substring(0, 8) + "...",
                    consumption,
                    baseLoad);

            Thread.sleep(simulationInterval);
        }
    }


    private static Properties loadConfiguration() {
        Properties config = new Properties();
        // Try to load from file
        try (InputStream input = new FileInputStream("config.properties")) {
            config.load(input);
            System.out.println("Configuration loaded from config.properties");
        } catch (Exception e) {
            System.out.println("config.properties not found, using defaults");
        }
        return config;
    }

    private static double calculateConsumption(double baseLoad, LocalDateTime time) {
        int hour = time.getHour();

        double timeMultiplier;
        if (hour >= 0 && hour < 6) {
            timeMultiplier = 0.5 + random.nextDouble() * 0.2;
        } else if (hour >= 6 && hour < 9) {
            timeMultiplier = 0.8 + random.nextDouble() * 0.4;
        } else if (hour >= 9 && hour < 17) {
            timeMultiplier = 0.7 + random.nextDouble() * 0.3;
        } else if (hour >= 17 && hour < 22) {
            timeMultiplier = 1.2 + random.nextDouble() * 0.6;
        } else {
            timeMultiplier = 0.8 + random.nextDouble() * 0.3;
        }

        double fluctuation = 0.9 + random.nextDouble() * 0.2;

        return baseLoad * timeMultiplier * fluctuation;
    }

    static class DeviceDataMessage {
        private String timestamp;
        private String deviceId;
        private double measurementValue;

        public DeviceDataMessage(String timestamp, String deviceId, double measurementValue) {
            this.timestamp = timestamp;
            this.deviceId = deviceId;
            this.measurementValue = measurementValue;
        }
    }
}