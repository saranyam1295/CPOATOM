package com.cpoatom.algorithms;

import com.cpoatom.models.EvaluationResult;
import com.cpoatom.models.IoTEnvironment;
import com.cpoatom.models.CloudSimIoTEnvironment;

public class HHOSMAAlgorithm extends BaseOptimizer {
    
    public HHOSMAAlgorithm(IoTEnvironment env) {
        super(env);
        
        this.env.setEfficiency(1.15);
        this.env.setUtilBias(0.90);
    }
    
    public HHOSMAAlgorithm(CloudSimIoTEnvironment env) {
        super(env);
        
        this.cloudSimEnv.setEfficiency(1.15);
        this.cloudSimEnv.setUtilBias(0.90);
    }
    
    @Override
    public double[] optimize() {
        for (int t = 0; t < maxIter; t++) {
            // Evaluate all individuals
            for (int i = 0; i < popSize; i++) {
                EvaluationResult result = evaluateSolution(population[i]);
                fitness[i] = result.getFitness();
                checkBest(i, fitness[i]);
                
                // Update position with random perturbation around best
                double[] newPos = new double[dim];
                for (int j = 0; j < dim; j++) {
                    newPos[j] = bestSolution[j] + (random.nextDouble() - 0.5) * 0.1;
                }
                population[i] = clip(newPos);
            }
        }
        
        return bestSolution;
    }
}
