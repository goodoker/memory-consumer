package com.example.memoryconsumer.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MemoryConsumerService {

    private final List<byte[]> memoryChunks = new ArrayList<>();

    public void consumeMemory(int megabytes) {
        int bytes = megabytes * 1024 * 1024;
        byte[] chunk = new byte[bytes];
        // Заполняем массив, чтобы память действительно была выделена
        for (int i = 0; i < chunk.length; i++) {
            chunk[i] = (byte) (i % 256);
        }
        memoryChunks.add(chunk);

        System.out.println("Consumed " + megabytes + " MB. Total chunks: " + memoryChunks.size());
    }

    public long getTotalConsumedMemory() {
        long total = 0;
        for (byte[] chunk : memoryChunks) {
            total += chunk.length;
        }
        return total / (1024 * 1024); // в MB
    }

    public void freeMemory() {
        memoryChunks.clear();
        System.gc();
        System.out.println("Memory freed");
    }
}