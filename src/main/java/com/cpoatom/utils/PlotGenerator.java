package com.cpoatom.utils;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Utility class for generating plots
 */
public class PlotGenerator {
    
    private static final Color[] COLORS = {
        new Color(76, 114, 176),   // Blue - CPOATOM
        new Color(85, 168, 104),   // Green - GGAPSO
        new Color(196, 78, 82),    // Red - HHOSMA
        new Color(129, 114, 178),  // Purple - EWOATOT
        new Color(204, 185, 116)   // Yellow - DEETOM
    };
    
    /**
     * Generate and save a line plot
     */
    public static void saveLinePlot(String filename, List<Object> xValues, 
                                   ExperimentData data, String metric,
                                   String xlabel, String ylabel, String title) {
        XYSeriesCollection dataset = new XYSeriesCollection();
        
        String[] algorithms = {"CPOATOM", "GGAPSO", "HHOSMA", "EWOATOT", "DEETOM"};
        
        for (String alg : algorithms) {
            XYSeries series = new XYSeries(alg);
            List<Double> values = data.getMetricData(alg, metric);
            
            for (int i = 0; i < xValues.size(); i++) {
                double x;
                if (xValues.get(i) instanceof Integer) {
                    x = ((Integer) xValues.get(i)).doubleValue();
                } else {
                    x = i; // For categorical data
                }
                series.add(x, values.get(i));
            }
            
            dataset.addSeries(series);
        }
        
        JFreeChart chart = ChartFactory.createXYLineChart(
            title,
            xlabel,
            ylabel,
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        customizeLinePlot(chart);
        
        try {
            ChartUtils.saveChartAsPNG(new File(filename), chart, 800, 600);
            System.out.println("Saved " + filename);
        } catch (IOException e) {
            System.err.println("Error saving chart: " + e.getMessage());
        }
    }
    
    /**
     * Generate and save a bar plot
     */
    public static void saveBarPlot(String filename, List<Object> xLabels,
                                  ExperimentData data, String metric,
                                  String ylabel, String title) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        String[] algorithms = {"CPOATOM", "GGAPSO", "HHOSMA", "EWOATOT", "DEETOM"};
        
        for (String alg : algorithms) {
            List<Double> values = data.getMetricData(alg, metric);
            for (int i = 0; i < xLabels.size(); i++) {
                dataset.addValue(values.get(i), alg, xLabels.get(i).toString());
            }
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            title,
            "",
            ylabel,
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        customizeBarPlot(chart);
        
        try {
            ChartUtils.saveChartAsPNG(new File(filename), chart, 1000, 600);
            System.out.println("Saved " + filename);
        } catch (IOException e) {
            System.err.println("Error saving chart: " + e.getMessage());
        }
    }
    
    private static void customizeLinePlot(JFreeChart chart) {
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        
        for (int i = 0; i < 5; i++) {
            renderer.setSeriesPaint(i, COLORS[i]);
            renderer.setSeriesStroke(i, new BasicStroke(2.0f));
            renderer.setSeriesShapesVisible(i, true);
        }
        
        plot.setRenderer(renderer);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
    }
    
    private static void customizeBarPlot(JFreeChart chart) {
        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        
        for (int i = 0; i < 5; i++) {
            renderer.setSeriesPaint(i, COLORS[i]);
        }
        
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
    }
}
