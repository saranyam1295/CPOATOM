package com.cpoatom.models;

/**
 * Represents a Cloud Node with computational resources
 */
public class CloudNode {
    private double mips;
    private double bandwidth; // in Mbps
    
    public CloudNode(double mips, double bandwidth) {
        this.mips = mips;
        this.bandwidth = bandwidth;
    }
    
    public double getMips() {
        return mips;
    }
    
    public double getBandwidth() {
        return bandwidth;
    }
}
