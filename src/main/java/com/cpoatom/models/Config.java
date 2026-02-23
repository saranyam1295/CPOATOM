package com.cpoatom.models;

/**
 * Configuration class containing all simulation parameters
 */
public class Config {
    // Task and Node Configuration
    public static final int NUM_TASKS = 50;
    public static final int NUM_EDGE_NODES = 40;
    
    // Latency Parameters (in seconds)
    public static final double LATENCY_EDGE = 0.015;
    public static final double LATENCY_CLOUD = 0.100;
    
    // Power Consumption (in Watts)
    public static final double POWER_EDGE_DYN = 60.0;
    public static final double POWER_CLOUD_DYN = 120.0;
    
    // MIPS Ranges
    public static final double MIPS_EDGE_MIN = 5000.0;
    public static final double MIPS_EDGE_MAX = 20000.0;
    public static final double MIPS_CLOUD_MIN = 20000.0;
    public static final double MIPS_CLOUD_MAX = 40000.0;
    
    // Bandwidth Ranges (in Mbps)
    public static final double BW_EDGE_MIN = 5000.0;
    public static final double BW_EDGE_MAX = 10000.0;
    public static final double BW_CLOUD_MIN = 1500.0;
    public static final double BW_CLOUD_MAX = 4000.0;
    
    // Task Data Size Range (in MB)
    public static final double TASK_DATA_MIN = 0.02;
    public static final double TASK_DATA_MAX = 0.15;
    
    // Economic Model Parameters
    public static final double PRICE_CLOUD_CPU = 4.5;
    public static final double PRICE_EDGE_CPU = 2.0;
    public static final double PRICE_CLOUD_BW = 0.8;
    public static final double PRICE_EDGE_BW = 0.4;
    public static final double WEIGHT_DELAY_COST = 3.5;
    
    // Algorithm Parameters
    public static final int POP_SIZE = 30;
    public static final int MAX_ITER = 20;
    public static final double W1 = 0.5; // Weight for delay
    public static final double W2 = 0.5; // Weight for energy
    
    // Coordination overhead
    public static final double COORD_OVERHEAD_PER_EDGE = 0.6;
    public static final double ENERGY_OVERHEAD_PER_EDGE = 1.2;
}
