package com.example.profilingdemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DemoController {

    // Static list to cause memory leak
    private static final List<byte[]> LEAKY_LIST = new ArrayList<>();

    @GetMapping("/leak")
    public String leakMemory() {
        // Allocate 10MB on each request and store it statically
        byte[] data = new byte[10 * 1024 * 1024];
        LEAKY_LIST.add(data);
        return "Added 10MB to the leaky list. Current size: " + LEAKY_LIST.size() + " items (" + (LEAKY_LIST.size() * 10) + " MB).";
    }

    @GetMapping("/block")
    public synchronized String blockThread() {
        try {
            // Block the thread for 60 seconds
            Thread.sleep(60000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Thread interrupted";
        }
        return "Thread blocked for 60 seconds and recovered.";
    }

    @GetMapping("/gc-pressure")
    public String causeGcPressure() {
        // Create 1 million short-lived objects to trigger GC
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 1_000_000; i++) {
            String tempString = "Pressure-" + i + "-" + Math.random();
            tempString.toUpperCase();
        }
        long duration = System.currentTimeMillis() - startTime;
        return "Created 1 million temporary objects in " + duration + " ms.";
    }
}
