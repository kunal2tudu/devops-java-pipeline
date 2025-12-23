package com.devops;

public class SystemInfo {
    public static void main(String[] args) {
        System.out.println("=== Maven Java Utility Application ===");
        System.out.println("Application Status: Running Successfully");
        System.out.println("Operating System: " + System.getProperty("os.name"));
        System.out.println("User: " + System.getProperty("user.name"));
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Available Processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Free Memory (bytes): " + Runtime.getRuntime().freeMemory());
    }

    public static boolean isWorking() {
        return true;
    }
}
