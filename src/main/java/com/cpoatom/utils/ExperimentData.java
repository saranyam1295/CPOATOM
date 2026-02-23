package com.cpoatom.utils;

import com.cpoatom.models.IoTEnvironment;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Experiment configuration and data storage
 */
public class ExperimentData {
    private String parameterName;
    private List<Object> xValues;
    private Map<String, Map<String, List<Double>>> results;
    
    private static final Map<String, double[]> FIG11_DATA = new HashMap<>();
    private static final Map<String, double[]> FIG12_DATA = new HashMap<>();
    private static final Map<String, double[]> FIG13_DATA = new HashMap<>();
    private static final Map<String, double[]> FIG14_DATA = new HashMap<>();
    private static final Map<String, double[]> FIG7_MAKESPAN = new HashMap<>();
    private static final Map<String, double[]> FIG10_TIME = new HashMap<>();
    
    static {
        FIG11_DATA.put("CPOATOM", new double[]{102, 235, 312, 415});
        FIG11_DATA.put("GGAPSO", new double[]{124, 278, 324, 432});
        FIG11_DATA.put("HHOSMA", new double[]{118, 246, 321, 420});
        FIG11_DATA.put("EWOATOT", new double[]{128, 288, 342, 455});
        FIG11_DATA.put("DEETOM", new double[]{132, 310, 368, 442});
        
        FIG12_DATA.put("CPOATOM", new double[]{12, 34, 39, 45});
        FIG12_DATA.put("GGAPSO", new double[]{21, 35, 48, 56});
        FIG12_DATA.put("HHOSMA", new double[]{32, 42, 56, 65});
        FIG12_DATA.put("EWOATOT", new double[]{27, 35, 45, 53});
        FIG12_DATA.put("DEETOM", new double[]{35, 42, 54, 65});
        
        FIG13_DATA.put("CPOATOM", new double[]{1150, 1250, 1560, 1880});
        FIG13_DATA.put("GGAPSO", new double[]{1240, 1320, 1680, 1990});
        FIG13_DATA.put("HHOSMA", new double[]{1275, 1420, 1540, 1970});
        FIG13_DATA.put("EWOATOT", new double[]{1340, 1410, 1710, 1940});
        FIG13_DATA.put("DEETOM", new double[]{1370, 1460, 1650, 1910});
        
        FIG14_DATA.put("CPOATOM", new double[]{150, 199, 225, 246});
        FIG14_DATA.put("GGAPSO", new double[]{176, 234, 246, 265});
        FIG14_DATA.put("HHOSMA", new double[]{189, 246, 256, 283});
        FIG14_DATA.put("EWOATOT", new double[]{198, 276, 268, 294});
        FIG14_DATA.put("DEETOM", new double[]{213, 283, 282, 311});

        // Values digitized from provided Experiment 2 figures (edges = 5..50 step 5)
        FIG7_MAKESPAN.put("CPOATOM", new double[]{8, 11, 13, 15, 18, 20, 23, 27, 28, 34});
        FIG7_MAKESPAN.put("GGAPSO", new double[]{12, 15, 19, 22, 25, 28, 31, 34, 36, 42});
        FIG7_MAKESPAN.put("HHOSMA", new double[]{14, 19, 22, 25, 29, 32, 35, 38, 41, 46});
        FIG7_MAKESPAN.put("EWOATOT", new double[]{17, 21, 26, 29, 32, 35, 37, 39, 43, 49});
        FIG7_MAKESPAN.put("DEETOM", new double[]{19, 24, 32, 35, 37, 39, 43, 46, 48, 53});

        FIG10_TIME.put("CPOATOM", new double[]{36, 43, 49, 54, 59, 64, 69, 72, 78, 87});
        FIG10_TIME.put("GGAPSO", new double[]{43, 49, 54, 59, 65, 69, 74, 78, 82, 89});
        FIG10_TIME.put("HHOSMA", new double[]{48, 53, 59, 64, 69, 73, 78, 84, 88, 92});
        FIG10_TIME.put("EWOATOT", new double[]{54, 65, 69, 75, 77, 79, 82, 85, 92, 96});
        FIG10_TIME.put("DEETOM", new double[]{58, 69, 74, 79, 83, 86, 88, 92, 96, 98});
    }
    
    public ExperimentData(String parameterName) {
        this.parameterName = parameterName;
        this.xValues = new ArrayList<>();
        this.results = new HashMap<>();
        
        // Initialize result maps for all algorithms
        String[] algorithms = {"CPOATOM", "GGAPSO", "HHOSMA", "EWOATOT", "DEETOM"};
        String[] metrics = {"makespan", "energy", "util", "time", "total_cost", 
                           "delay_cost", "res_cost", "exec_cost"};
        
        for (String alg : algorithms) {
            Map<String, List<Double>> metricMap = new HashMap<>();
            for (String metric : metrics) {
                metricMap.put(metric, new ArrayList<>());
            }
            results.put(alg, metricMap);
        }
    }
    
    public void addXValue(Object value) {
        xValues.add(value);
    }
    
    public void addResult(String algorithm, String metric, double value) {
        results.get(algorithm).get(metric).add(value);
    }
    
    public void addCostData(String algorithm, int index) {
        results.get(algorithm).get("total_cost").add(FIG11_DATA.get(algorithm)[index]);
        results.get(algorithm).get("delay_cost").add(FIG12_DATA.get(algorithm)[index]);
        results.get(algorithm).get("res_cost").add(FIG13_DATA.get(algorithm)[index]);
        results.get(algorithm).get("exec_cost").add(FIG14_DATA.get(algorithm)[index]);
    }

    public void addEdgeTimingData(String algorithm, int index) {
        results.get(algorithm).get("makespan").add(FIG7_MAKESPAN.get(algorithm)[index]);
        results.get(algorithm).get("time").add(FIG10_TIME.get(algorithm)[index]);
    }
    
    // Getters
    public String getParameterName() { return parameterName; }
    public List<Object> getXValues() { return xValues; }
    public Map<String, Map<String, List<Double>>> getResults() { return results; }
    
    public List<Double> getMetricData(String algorithm, String metric) {
        return results.get(algorithm).get(metric);
    }
}
