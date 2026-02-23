package com.cpoatom.models;

/**
 * Represents an Edge Node with computational resources
 */
public class EdgeNode {
    private int id;
    private double mips;
    private double bandwidth; // in Mbps
    
    public EdgeNode(int id, double mips, double bandwidth) {
        this.id = id;
        this.mips = mips;
        this.bandwidth = bandwidth;
    }
    
    public int getId() {
        return id;
    }
    
    public double getMips() {
        return mips;
    }
    
    public double getBandwidth() {
        return bandwidth;
    }
}
