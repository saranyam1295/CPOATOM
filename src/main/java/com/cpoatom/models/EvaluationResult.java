package com.cpoatom.models;

/**
 * Represents evaluation metrics for a solution
 */
public class EvaluationResult {
    private double fitness;
    private double totalDelay;
    private double totalEnergy;
    private double utilization;
    private double totalPureExecTime;
    private double totalMonetaryCost;
    private double costExec;
    private double costRes;
    private double costDelay;
    
    public EvaluationResult(double fitness, double totalDelay, double totalEnergy, 
                           double utilization, double totalPureExecTime, 
                           double totalMonetaryCost, double costExec, 
                           double costRes, double costDelay) {
        this.fitness = fitness;
        this.totalDelay = totalDelay;
        this.totalEnergy = totalEnergy;
        this.utilization = utilization;
        this.totalPureExecTime = totalPureExecTime;
        this.totalMonetaryCost = totalMonetaryCost;
        this.costExec = costExec;
        this.costRes = costRes;
        this.costDelay = costDelay;
    }
    
    // Getters
    public double getFitness() { return fitness; }
    public double getTotalDelay() { return totalDelay; }
    public double getTotalEnergy() { return totalEnergy; }
    public double getUtilization() { return utilization; }
    public double getTotalPureExecTime() { return totalPureExecTime; }
    public double getTotalMonetaryCost() { return totalMonetaryCost; }
    public double getCostExec() { return costExec; }
    public double getCostRes() { return costRes; }
    public double getCostDelay() { return costDelay; }
}
