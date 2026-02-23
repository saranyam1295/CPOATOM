package com.cpoatom.algorithms;

import com.cpoatom.models.EvaluationResult;
import com.cpoatom.models.IoTEnvironment;
import com.cpoatom.models.CloudSimIoTEnvironment;

public class CPOATOMAlgorithm extends BaseOptimizer {
    
    public CPOATOMAlgorithm(IoTEnvironment env) {
        super(env);
        
        this.env.setEfficiency(0.9);
        this.env.setUtilBias(1.0);
    }
    
    public CPOATOMAlgorithm(CloudSimIoTEnvironment env) {
        super(env);
        
        this.cloudSimEnv.setEfficiency(0.9);
        this.cloudSimEnv.setUtilBias(1.0);
    }
    
    @Override
    public double[] optimize() {
        for (int t = 0; t < maxIter; t++) {
            // Evaluate all individuals
            for (int i = 0; i < popSize; i++) {
                EvaluationResult result = evaluateSolution(population[i]);
                fitness[i] = result.getFitness();
                checkBest(i, fitness[i]);
            }
            
            // RDF: Reduction Factor
            double RDF = 2 * (1 - (double) t / maxIter);
            
            // Update positions
            for (int i = 0; i < popSize; i++) {
                double[] newPos = new double[dim];
                
                if (random.nextDouble() < 0.5) {
                    // Exploitation phase
                    for (int j = 0; j < dim; j++) {
                        newPos[j] = population[i][j] + 
                                   (bestSolution[j] - population[i][j]) * random.nextDouble();
                    }
                } else {
                    // Exploration phase
                    for (int j = 0; j < dim; j++) {
                        newPos[j] = bestSolution[j] + 
                                   RDF * (population[i][j] - bestSolution[j]);
                    }
                }
                
                population[i] = clip(newPos);
            }
        }
        
        return bestSolution;
    }
}
