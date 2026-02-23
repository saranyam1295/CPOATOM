package com.cpoatom.algorithms;

import com.cpoatom.models.EvaluationResult;
import com.cpoatom.models.IoTEnvironment;
import com.cpoatom.models.CloudSimIoTEnvironment;

public class DEETOMAlgorithm extends BaseOptimizer {
    
    public DEETOMAlgorithm(IoTEnvironment env) {
        super(env);
        
        this.env.setEfficiency(1.3);
        this.env.setUtilBias(0.80);
    }
    
    public DEETOMAlgorithm(CloudSimIoTEnvironment env) {
        super(env);
        
        this.cloudSimEnv.setEfficiency(1.3);
        this.cloudSimEnv.setUtilBias(0.80);
    }
    
    @Override
    public double[] optimize() {
        for (int t = 0; t < maxIter; t++) {
            // Evaluate all individuals
            for (int i = 0; i < popSize; i++) {
                EvaluationResult result = evaluateSolution(population[i]);
                fitness[i] = result.getFitness();
                checkBest(i, fitness[i]);
                
                // Differential evolution-style update
                double[] newPos = new double[dim];
                for (int j = 0; j < dim; j++) {
                    newPos[j] = population[i][j] + 0.5 * (bestSolution[j] - population[i][j]);
                }
                population[i] = clip(newPos);
            }
        }
        
        return bestSolution;
    }
}
