package com.pharmacy.inventory.service;

import com.fazecast.jSerialComm.SerialPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class EnvironmentService {
    private static volatile double warehouseTemp = 0.0;
    private static volatile double warehouseHum = 0.0;
    private static volatile double outsideTemp = 0.0;
    private static volatile boolean sensorConnected = false;

    private final String portName;
    private final AtomicBoolean started = new AtomicBoolean(false);

    public EnvironmentService(@Value("${pharmacy.sensors.env-port:COM8}") String portName) {
        this.portName = portName;
    }

    public void start() {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        Thread thread = new Thread(() -> {
            SerialPort port = SerialPort.getCommPort(portName);
            port.setBaudRate(9600);
            port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 0, 0);

            if (port.openPort()) {
                sensorConnected = true;
                System.out.println("Environment Service: Connected to " + portName);

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(port.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String data = line.trim();
                        if (data.isEmpty()) continue;

                        parseArduinoInput(data);
                    }
                } catch (Exception e) {
                    System.err.println("Serial Read Error: " + e.getMessage());
                } finally {
                    sensorConnected = false;
                    port.closePort();
                }
            } else {
                sensorConnected = false;
                System.err.println("Environment Service: Could not open " + portName + " (sensor offline).");
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void parseArduinoInput(String data) {
        try {
            if (data.startsWith("TEMP:")) {
                warehouseTemp = Double.parseDouble(data.substring(5));
            } else if (data.startsWith("HUM:")) {
                warehouseHum = Double.parseDouble(data.substring(4));
            } else {
                outsideTemp = Double.parseDouble(data);
            }
        } catch (NumberFormatException e) {
            // Ignore lines that aren't valid numbers
        }
    }

    public static boolean isSensorConnected() { return sensorConnected; }
    public static double getWarehouseTemp() { return warehouseTemp; }
    public static double getWarehouseHum() { return warehouseHum; }
    public static double getOutsideTemp() { return outsideTemp; }

    public static double getTemp() { return warehouseTemp; }
    public static double getHum() { return warehouseHum; }
}
