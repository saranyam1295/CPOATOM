package com.cpoatom.models;

/**
 * Represents an IoT Task
 */
public class Task {
    private int id;
    private double dataSize; // in MB
    
    public Task(int id, double dataSize) {
        this.id = id;
        this.dataSize = dataSize;
    }
    
    public int getId() {
        return id;
    }
    
    public double getDataSize() {
        return dataSize;
    }
    
    public void setDataSize(double dataSize) {
        this.dataSize = dataSize;
    }
}
