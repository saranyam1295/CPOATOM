package com.cpoatom.algorithms;

import com.cpoatom.models.EvaluationResult;
import com.cpoatom.models.IoTEnvironment;
import com.cpoatom.models.CloudSimIoTEnvironment;

public class GGAPSOAlgorithm extends BaseOptimizer {
    
    public GGAPSOAlgorithm(IoTEnvironment env) {
        super(env);
        
        this.env.setEfficiency(1.10);
        this.env.setUtilBias(0.95);
    }
    
    public GGAPSOAlgorithm(CloudSimIoTEnvironment env) {
        super(env);
        
        this.cloudSimEnv.setEfficiency(1.10);
        this.cloudSimEnv.setUtilBias(0.95);
    }
    
    @Override
    public double[] optimize() {
        for (int t = 0; t < maxIter; t++) {
            // Evaluate all individuals
            for (int i = 0; i < popSize; i++) {
                EvaluationResult result = evaluateSolution(population[i]);
                fitness[i] = result.getFitness();
                checkBest(i, fitness[i]);
                
                // Update position towards best solution
                double[] newPos = new double[dim];
                for (int j = 0; j < dim; j++) {
                    newPos[j] = population[i][j] + 0.1 * (bestSolution[j] - population[i][j]);
                }
                population[i] = clip(newPos);
            }
        }
        
        return bestSolution;
    }
}
