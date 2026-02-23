package com.cpoatom.algorithms;

import com.cpoatom.models.Config;
import com.cpoatom.models.EvaluationResult;
import com.cpoatom.models.IoTEnvironment;
import com.cpoatom.models.CloudSimIoTEnvironment;
import java.util.Random;

/**
 * Base class for all optimization algorithms
 * Supports both simple IoTEnvironment and CloudSim-integrated CloudSimIoTEnvironment
 */
public abstract class BaseOptimizer {
    protected IoTEnvironment env;
    protected CloudSimIoTEnvironment cloudSimEnv;
    protected boolean useCloudSim;
    protected int dim;
    protected int popSize;
    protected int maxIter;
    protected double[][] population;
    protected double[] fitness;
    protected double[] bestSolution;
    protected double bestFitness;
    protected Random random;
    
    public BaseOptimizer(IoTEnvironment env) {
        this.env = env;
        this.useCloudSim = false;
        initializeOptimizer(env.getNTasks());
    }
    
    public BaseOptimizer(CloudSimIoTEnvironment cloudSimEnv) {
        this.cloudSimEnv = cloudSimEnv;
        this.useCloudSim = true;
        initializeOptimizer(cloudSimEnv.getNTasks());
    }
    
    private void initializeOptimizer(int nTasks) {
        this.dim = nTasks;
        this.popSize = Config.POP_SIZE;
        this.maxIter = Config.MAX_ITER;
        this.random = new Random();
        
        // Initialize population
        this.population = new double[popSize][dim];
        this.fitness = new double[popSize];
        this.bestFitness = Double.MAX_VALUE;
        
        // Random initialization
        for (int i = 0; i < popSize; i++) {
            for (int j = 0; j < dim; j++) {
                population[i][j] = random.nextDouble();
            }
        }
    }
    
    /**
     * Main optimization method - to be implemented by subclasses
     */
    public abstract double[] optimize();
    
    /**
     * Check if current solution is the best and update
     */
    protected void checkBest(int idx, double fit) {
        if (fit < bestFitness) {
            bestFitness = fit;
            bestSolution = population[idx].clone();
        }
    }
    
    /**
     * Clip values to [0, 1] range
     */
    protected double[] clip(double[] arr) {
        double[] clipped = new double[arr.length];
        for (int i = 0; i < arr.length; i++) {
            clipped[i] = Math.max(0.0, Math.min(1.0, arr[i]));
        }
        return clipped;
    }
    
    /**
     * Evaluate a solution using the appropriate environment
     */
    protected EvaluationResult evaluateSolution(double[] solution) {
        if (useCloudSim) {
            return cloudSimEnv.evaluate(solution);
        } else {
            return env.evaluate(solution);
        }
    }
    
    // Getters
    public double[] getBestSolution() {
        return bestSolution;
    }
    
    public double getBestFitness() {
        return bestFitness;
    }
    
    public IoTEnvironment getEnv() {
        return env;
    }
    
    public CloudSimIoTEnvironment getCloudSimEnv() {
        return cloudSimEnv;
    }
}
