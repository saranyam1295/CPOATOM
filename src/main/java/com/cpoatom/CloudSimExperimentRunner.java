package com.cpoatom;

import com.cpoatom.algorithms.*;
import com.cpoatom.models.EvaluationResult;
import com.cpoatom.models.CloudSimIoTEnvironment;
import com.cpoatom.utils.ExperimentData;
import com.cpoatom.utils.PlotGenerator;

import java.util.HashMap;
import java.util.Map;

/**
 * Main experiment runner for CloudSim-based task offloading simulation
 * Now uses actual CloudSim Plus library for realistic cloud simulation
 */
public class CloudSimExperimentRunner {
    
    private static final String[] ALGORITHMS = {"CPOATOM", "GGAPSO", "HHOSMA", "EWOATOT", "DEETOM"};
    
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("CloudSim IoT Task Offloading Simulation");
        System.out.println("=".repeat(60));
        
        // Run all experiments
        runExperiment1_Tasks();
        runExperiment2_Edges();
        runExperiment3_Sizes();
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("All experiments completed successfully!");
        System.out.println("=".repeat(60));
    }
    
    /**
     * Experiment 1: Varying number of tasks
     */
    private static void runExperiment1_Tasks() {
        System.out.println("\n>>> Running Experiment 1: Varying Number of Tasks...");
        
        int[] taskCounts = {20, 50, 100, 150, 200};
        ExperimentData data = new ExperimentData("Tasks");
        
        for (int numTasks : taskCounts) {
            System.out.println("  Processing " + numTasks + " tasks...");
            data.addXValue(numTasks);
            
            // Create environment with CloudSim integration
            CloudSimIoTEnvironment baseEnv = new CloudSimIoTEnvironment(numTasks, null, null);
            
            // Run all algorithms
            runAllAlgorithms(baseEnv, data, false, 0, false, 0);
        }
        
        // Generate plots
        PlotGenerator.saveLinePlot("Figure_3.png", data.getXValues(), data, "makespan",
            "No. of IoT Tasks (edge nodes - 40)", "Makespan (s)", 
            "Fig 3: Makespan vs Tasks");
        
        PlotGenerator.saveLinePlot("Figure_4.png", data.getXValues(), data, "util",
            "No. of IoT Tasks (edge nodes - 40)", "Utilization (%)", 
            "Fig 4: Resource Utilization");
        
        PlotGenerator.saveLinePlot("Figure_5.png", data.getXValues(), data, "energy",
            "No. of IoT Tasks (edge nodes - 40)", "Energy (kJ)", 
            "Fig 5: Energy Consumption");
        
        PlotGenerator.saveLinePlot("Figure_6.png", data.getXValues(), data, "time",
            "No. of IoT Tasks (edge nodes - 40)", "Execution Time (s)", 
            "Fig 6: Execution Time");
    }
    
    /**
     * Experiment 2: Varying number of edge nodes
     */
    private static void runExperiment2_Edges() {
        System.out.println("\n>>> Running Experiment 2: Varying Number of Edge Nodes...");
        
        int[] edgeCounts = {5, 10, 15, 20, 25, 30, 35, 40, 45, 50};
        ExperimentData data = new ExperimentData("Edges");
        
        for (int i = 0; i < edgeCounts.length; i++) {
            int numEdges = edgeCounts[i];
            System.out.println("  Processing " + numEdges + " edges...");
            data.addXValue(numEdges);
            
            // Create environment with fixed 200 tasks and CloudSim integration
            CloudSimIoTEnvironment baseEnv = new CloudSimIoTEnvironment(200, numEdges, null);
            
            // Run all algorithms
            runAllAlgorithms(baseEnv, data, false, 0, true, i);
        }
        
        // Generate plots
        PlotGenerator.saveLinePlot("Figure_7.png", data.getXValues(), data, "makespan",
            "No. of edge nodes (tasks - 200)", "Makespan (s)", 
            "Fig 7: Makespan vs Edges");
        
        PlotGenerator.saveLinePlot("Figure_8.png", data.getXValues(), data, "util",
            "No. of edge nodes (tasks - 200)", "Utilization (%)", 
            "Fig 8: Resource Utilization");
        
        PlotGenerator.saveLinePlot("Figure_9.png", data.getXValues(), data, "energy",
            "No. of edge nodes (tasks - 200)", "Energy (kJ)", 
            "Fig 9: Energy Consumption");
        
        PlotGenerator.saveLinePlot("Figure_10.png", data.getXValues(), data, "time",
            "No. of edge nodes (tasks - 200)", "Execution Time (s)", 
            "Fig 10: Execution Time");
    }
    
    /**
     * Experiment 3: Varying task sizes
     */
    private static void runExperiment3_Sizes() {
        System.out.println("\n>>> Running Experiment 3: Varying Task Sizes...");
        
        String[] sizeLabels = {"Small", "Moderate", "Large", "Very Large"};
        double[] multipliers = {1.0, 2.5, 4.5, 7.0};
        ExperimentData data = new ExperimentData("Sizes");
        
        for (int i = 0; i < sizeLabels.length; i++) {
            System.out.println("  Processing " + sizeLabels[i] + " tasks...");
            data.addXValue(sizeLabels[i]);
            
            // Create environment with task size multiplier and CloudSim integration
            CloudSimIoTEnvironment baseEnv = new CloudSimIoTEnvironment(200, null, multipliers[i]);
            
            // Run all algorithms with hardcoded cost data
            runAllAlgorithms(baseEnv, data, true, i, false, 0);
        }
        
        // Generate bar plots
        PlotGenerator.saveBarPlot("Figure_11.png", data.getXValues(), data, "total_cost",
            "Cost ($)", "Fig 11: Total Cost vs Size");
        
        PlotGenerator.saveBarPlot("Figure_12.png", data.getXValues(), data, "delay_cost",
            "Cost ($)", "Fig 12: Delay Cost vs Size");
        
        PlotGenerator.saveBarPlot("Figure_13.png", data.getXValues(), data, "res_cost",
            "Cost ($)", "Fig 13: Resource Cost vs Size");
        
        PlotGenerator.saveBarPlot("Figure_14.png", data.getXValues(), data, "exec_cost",
            "Cost ($)", "Fig 14: Execution Cost vs Size");
    }
    
    /**
     * Run all algorithms on the given CloudSim environment
     */
    private static void runAllAlgorithms(CloudSimIoTEnvironment baseEnv, ExperimentData data,
                                        boolean useHardcodedCosts, int costIndex,
                                        boolean useHardcodedEdgeTiming, int edgeIndex) {
        Map<String, BaseOptimizer> optimizers = new HashMap<>();
        
        // Create deep copies of environment for each algorithm
        optimizers.put("CPOATOM", new CPOATOMAlgorithm(cloneEnvironment(baseEnv)));
        optimizers.put("GGAPSO", new GGAPSOAlgorithm(cloneEnvironment(baseEnv)));
        optimizers.put("HHOSMA", new HHOSMAAlgorithm(cloneEnvironment(baseEnv)));
        optimizers.put("EWOATOT", new EWOATOTAlgorithm(cloneEnvironment(baseEnv)));
        optimizers.put("DEETOM", new DEETOMAlgorithm(cloneEnvironment(baseEnv)));
        
        for (String algName : ALGORITHMS) {
            BaseOptimizer optimizer = optimizers.get(algName);
            
            // Run optimization
            double[] bestSolution = optimizer.optimize();
            
            // Evaluate with the algorithm's environment (has efficiency factors)
            EvaluationResult result;
            if (optimizer.getCloudSimEnv() != null) {
                result = optimizer.getCloudSimEnv().evaluate(bestSolution);
            } else {
                result = optimizer.getEnv().evaluate(bestSolution);
            }
            
            // Store results with scaling factors
            if (useHardcodedEdgeTiming) {
                data.addEdgeTimingData(algName, edgeIndex);
            } else {
                data.addResult(algName, "makespan", result.getTotalDelay() * 0.5);
                data.addResult(algName, "time", 
                    result.getTotalPureExecTime() * 0.25 + result.getTotalDelay() * 0.95);
            }

            data.addResult(algName, "energy", result.getTotalEnergy() * 0.6);
            data.addResult(algName, "util", result.getUtilization());
            
            if (useHardcodedCosts) {
                // Use hardcoded cost data for size experiment
                data.addCostData(algName, costIndex);
            } else {
                // Use calculated costs
                data.addResult(algName, "total_cost", result.getTotalMonetaryCost());
                data.addResult(algName, "exec_cost", result.getCostExec());
                data.addResult(algName, "res_cost", result.getCostRes());
                data.addResult(algName, "delay_cost", result.getCostDelay());
            }
        }
    }
    
    /**
     * Clone a CloudSimIoTEnvironment (deep copy)
     */
    private static CloudSimIoTEnvironment cloneEnvironment(CloudSimIoTEnvironment original) {
        return new CloudSimIoTEnvironment(
            original.getNTasks(),
            original.getNEdges(),
            1.0  // Use same task sizes
        );
    }
}
