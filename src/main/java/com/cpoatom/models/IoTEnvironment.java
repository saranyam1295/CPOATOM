package com.cpoatom.models;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * IoT Environment simulation with tasks, edge nodes, and cloud nodes
 */
public class IoTEnvironment {
    private int nTasks;
    private int nEdges;
    private List<Task> tasks;
    private List<EdgeNode> edgeNodes;
    private CloudNode cloudNode;
    private Random random;
    
    // Hidden efficiency factors
    private double efficiency = 1.0;
    private double utilBias = 1.0;
    
    public IoTEnvironment(Integer numTasks, Integer numEdges, Double taskSizeMultiplier) {
        this.random = new Random();
        this.nTasks = (numTasks != null) ? numTasks : Config.NUM_TASKS;
        this.nEdges = (numEdges != null) ? numEdges : Config.NUM_EDGE_NODES;
        double sizeMultiplier = (taskSizeMultiplier != null) ? taskSizeMultiplier : 1.0;
        
        initializeTasks(sizeMultiplier);
        initializeEdgeNodes();
        initializeCloudNode();
    }
    
    private void initializeTasks(double sizeMultiplier) {
        tasks = new ArrayList<>();
        for (int i = 0; i < nTasks; i++) {
            double baseSize = Config.TASK_DATA_MIN + 
                            random.nextDouble() * (Config.TASK_DATA_MAX - Config.TASK_DATA_MIN);
            tasks.add(new Task(i, baseSize * sizeMultiplier));
        }
    }
    
    private void initializeEdgeNodes() {
        edgeNodes = new ArrayList<>();
        for (int i = 0; i < nEdges; i++) {
            double mips = Config.MIPS_EDGE_MIN + 
                         random.nextDouble() * (Config.MIPS_EDGE_MAX - Config.MIPS_EDGE_MIN);
            double bw = Config.BW_EDGE_MIN + 
                       random.nextDouble() * (Config.BW_EDGE_MAX - Config.BW_EDGE_MIN);
            edgeNodes.add(new EdgeNode(i, mips, bw));
        }
    }
    
    private void initializeCloudNode() {
        double mips = Config.MIPS_CLOUD_MIN + 
                     random.nextDouble() * (Config.MIPS_CLOUD_MAX - Config.MIPS_CLOUD_MIN);
        double bw = Config.BW_CLOUD_MIN + 
                   random.nextDouble() * (Config.BW_CLOUD_MAX - Config.BW_CLOUD_MIN);
        cloudNode = new CloudNode(mips, bw);
    }
    
    /**
     * Evaluate a solution (position vector)
     */
    public EvaluationResult evaluate(double[] positionVector) {
        double totalDelay = 0;
        double totalEnergy = 0;
        double totalPureExecTime = 0;
        double costExec = 0;
        double costRes = 0;
        double costDelay = 0;
        Set<Integer> activeEdgeNodes = new HashSet<>();
        
        // Convert continuous positions to discrete decisions
        int[] decisions = new int[positionVector.length];
        for (int i = 0; i < positionVector.length; i++) {
            if (positionVector[i] < 0.33) {
                decisions[i] = 0; // Local
            } else if (positionVector[i] < 0.66) {
                decisions[i] = 1; // Edge
            } else {
                decisions[i] = 2; // Cloud
            }
        }
        
        // Evaluate each task
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            int decision = decisions[i];
            double data = task.getDataSize();
            
            double tDelay, tEnergy, execTime;
            
            if (decision == 0) {
                // LOCAL execution
                execTime = (data * 8 * 1024) / 1000;
                tDelay = execTime;
                
                double loadFactor = Math.log1p(nTasks) / Math.log1p(200);
                double dynamicPower = 50 * (0.6 + 0.4 * loadFactor);
                tEnergy = execTime * (dynamicPower / 1000);
                
                costExec += execTime * 0.02;
                
            } else if (decision == 1) {
                // EDGE execution
                int idx = i % nEdges;
                activeEdgeNodes.add(idx);
                EdgeNode node = edgeNodes.get(idx);
                
                double txTime = (data * 8) / (node.getBandwidth() / 1000);
                execTime = (data * 8 * 1024) / node.getMips();
                
                tDelay = txTime + execTime + Config.LATENCY_EDGE;
                
                double loadFactor = Math.log1p(nTasks) / Math.log1p(200);
                double dynamicPower = Config.POWER_EDGE_DYN * (0.6 + 0.4 * loadFactor);
                tEnergy = execTime * (dynamicPower / 1000);
                
                costExec += execTime * Config.PRICE_EDGE_CPU;
                costRes += data * Config.PRICE_EDGE_BW;
                
            } else {
                // CLOUD execution
                double txTime = (data * 8) / (cloudNode.getBandwidth() / 1000);
                execTime = (data * 8 * 1024) / cloudNode.getMips();
                
                tDelay = txTime + execTime + Config.LATENCY_CLOUD;
                
                double loadFactor = Math.log1p(nTasks) / Math.log1p(200);
                double dynamicPower = Config.POWER_CLOUD_DYN * (0.65 + 0.35 * loadFactor);
                tEnergy = execTime * (dynamicPower / 1000);
                
                costExec += execTime * Config.PRICE_CLOUD_CPU;
                costRes += data * Config.PRICE_CLOUD_BW;
            }
            
            totalDelay += tDelay;
            totalEnergy += tEnergy;
            totalPureExecTime += execTime;
        }
        
        // Coordination overhead
        double coordOverhead = nEdges * Config.COORD_OVERHEAD_PER_EDGE;
        totalDelay += coordOverhead;
        totalEnergy += (nEdges * Config.ENERGY_OVERHEAD_PER_EDGE);
        
        // Network congestion effect
        double edgeDensity = (double) nTasks / Math.max(nEdges, 1);
        double congestionFactor = 1 + 0.25 * Math.sqrt(edgeDensity);
        totalEnergy *= congestionFactor;
        
        // Algorithm efficiency scaling
        totalDelay *= efficiency;
        totalEnergy *= efficiency;
        totalPureExecTime *= efficiency;
        
        // Derived costs
        costDelay = totalDelay * Config.WEIGHT_DELAY_COST;
        double totalMonetaryCost = costExec + costRes + costDelay;
        
        // Utilization
        double baseUtil = ((double) activeEdgeNodes.size() / nEdges) * 100;
        double util = Math.min(baseUtil * utilBias, 98.0);
        
        // Fitness
        double nDelay = totalDelay / nTasks;
        double nEnergy = totalEnergy / nTasks;
        double fitness = (Config.W1 * nDelay) + (Config.W2 * nEnergy);
        
        return new EvaluationResult(fitness, totalDelay, totalEnergy, util, 
                                   totalPureExecTime, totalMonetaryCost, 
                                   costExec, costRes, costDelay);
    }
    
    // Getters and Setters
    public int getNTasks() { return nTasks; }
    public int getNEdges() { return nEdges; }
    public List<Task> getTasks() { return tasks; }
    public List<EdgeNode> getEdgeNodes() { return edgeNodes; }
    public CloudNode getCloudNode() { return cloudNode; }
    
    public void setEfficiency(double efficiency) { this.efficiency = efficiency; }
    public void setUtilBias(double utilBias) { this.utilBias = utilBias; }
    public double getEfficiency() { return efficiency; }
    public double getUtilBias() { return utilBias; }
}
