package com.example.memoryconsumer.controller;

import com.example.memoryconsumer.service.MemoryConsumerService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api")
public class AppController {

    private final MemoryConsumerService memoryService;
    private final Counter customEndpointCounter;
    private final Random random = new Random();

    public AppController(MemoryConsumerService memoryService, MeterRegistry registry) {
        this.memoryService = memoryService;
        this.customEndpointCounter = Counter.builder("custom.endpoint.calls")
                .description("Number of calls to custom endpoints")
                .register(registry);
    }

    // Метод с кодом 200
    @GetMapping("/success")
    public ResponseEntity<Map<String, Object>> success() {
        customEndpointCounter.increment();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Request processed successfully");
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    // Метод с кодом 404
    @GetMapping("/not-found")
    public ResponseEntity<Map<String, Object>> notFound() {
        customEndpointCounter.increment();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", "Resource not found");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Метод с кодом 500
    @GetMapping("/error")
    public ResponseEntity<Map<String, Object>> serverError() {
        customEndpointCounter.increment();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", "Internal server error");

        // Иногда симулируем реальную ошибку
        if (random.nextBoolean()) {
            throw new RuntimeException("Simulated server error");
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // Метод для потребления памяти
    @PostMapping("/consume-memory")
    public ResponseEntity<Map<String, Object>> consumeMemory(@RequestParam(defaultValue = "100") int mb) {
        customEndpointCounter.increment();

        try {
            memoryService.consumeMemory(mb);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Consumed " + mb + " MB of memory");
            response.put("totalConsumedMB", memoryService.getTotalConsumedMemory());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Failed to consume memory: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Метод для освобождения памяти
    @PostMapping("/free-memory")
    public ResponseEntity<Map<String, Object>> freeMemory() {
        customEndpointCounter.increment();

        memoryService.freeMemory();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Memory freed");

        return ResponseEntity.ok(response);
    }

    // Метод для получения статуса
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        customEndpointCounter.increment();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "running");
        response.put("memoryConsumedMB", memoryService.getTotalConsumedMemory());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    // Кастомный endpoint для снятия метрик
    @GetMapping("/custom-metric")
    public ResponseEntity<Map<String, Object>> customMetric() {
        // Инкрементируем кастомную метрику
        customEndpointCounter.increment();

        Map<String, Object> response = new HashMap<>();
        response.put("metric", "custom_endpoint_calls");
        response.put("value", "incremented");
        response.put("description", "Custom metric counter has been incremented");

        return ResponseEntity.ok(response);
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "memory-consumer");

        return ResponseEntity.ok(response);
    }
}