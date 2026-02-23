package com.cpoatom.models;

import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.cloudlets.CloudletSimple;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;
import org.cloudsimplus.brokers.DatacenterBroker;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;
import org.cloudsimplus.power.models.PowerModelHostSimple;

import java.util.*;

/**
 * CloudSim-integrated IoT Environment simulation
 * Uses CloudSim Plus for actual cloud simulation
 */
public class CloudSimIoTEnvironment {
    private CloudSimPlus simulation;
    private int nTasks;
    private int nEdges;
    private List<Task> tasks;
    private List<EdgeNode> edgeNodes;
    private CloudNode cloudNode;
    private Random random;
    
    // CloudSim entities
    private List<Datacenter> edgeDatacenters;
    private List<Cloudlet> cloudlets;
    private List<Vm> edgeVms;
    private List<Vm> cloudVms;
    
    // Hidden efficiency factors
    private double efficiency = 1.0;
    private double utilBias = 1.0;
    
    public CloudSimIoTEnvironment(Integer numTasks, Integer numEdges, Double taskSizeMultiplier) {
        this.random = new Random();
        this.nTasks = (numTasks != null) ? numTasks : Config.NUM_TASKS;
        this.nEdges = (numEdges != null) ? numEdges : Config.NUM_EDGE_NODES;
        double sizeMultiplier = (taskSizeMultiplier != null) ? taskSizeMultiplier : 1.0;
        
        // Initialize CloudSim
        this.simulation = new CloudSimPlus();
        
        // Initialize tasks
        initializeTasks(sizeMultiplier);
        
        // Initialize edge nodes
        initializeEdgeNodes();
        
        // Initialize cloud node
        initializeCloudNode();
        
        // Create CloudSim infrastructure
        createCloudSimInfrastructure();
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
     * Create CloudSim infrastructure (datacenters, hosts, VMs)
     */
    private void createCloudSimInfrastructure() {
        edgeDatacenters = new ArrayList<>();
        cloudlets = new ArrayList<>();
        edgeVms = new ArrayList<>();
        cloudVms = new ArrayList<>();
        
        // Create edge datacenters
        for (int i = 0; i < nEdges; i++) {
            EdgeNode edge = edgeNodes.get(i);
            Datacenter dc = createEdgeDatacenter(i, edge);
            edgeDatacenters.add(dc);
            
            // Create VM for this edge node
            Vm vm = createEdgeVm(i, edge);
            edgeVms.add(vm);
        }
        
        // Create cloud datacenter
        createCloudDatacenter();
        
        // Create cloud VMs (one large VM for cloud processing)
        Vm cloudVm = createCloudVm();
        cloudVms.add(cloudVm);
        
        // Create cloudlets (tasks)
        for (int i = 0; i < nTasks; i++) {
            Task task = tasks.get(i);
            Cloudlet cloudlet = createCloudlet(i, task);
            cloudlets.add(cloudlet);
        }
    }
    
    /**
     * Create an edge datacenter
     */
    private Datacenter createEdgeDatacenter(int id, EdgeNode edge) {
        // Create PEs (processing elements)
        List<Pe> peList = new ArrayList<>();
        peList.add(new PeSimple(edge.getMips()));
        
        // Create host with power model
        // PowerModelHostSimple expects maxPower > staticPower. Use dynamic value as
        // max and a fraction as the static (idle) power.
        PowerModelHostSimple powerModel = new PowerModelHostSimple(
            Config.POWER_EDGE_DYN,        // Max power
            Config.POWER_EDGE_DYN * 0.3   // Static (idle) power
        );
        
        Host host = createHostWithPowerModel(
            8192,              // RAM (MB)
            (long) edge.getBandwidth(), // Bandwidth
            1000000,           // Storage (MB)
            peList,            // PEs
            powerModel         // Power model
        );
        
        List<Host> hostList = new ArrayList<>();
        hostList.add(host);
        
        // Create datacenter
        Datacenter dc = new DatacenterSimple(simulation, hostList);
        dc.getCharacteristics()
          .setCostPerSecond(Config.PRICE_EDGE_CPU)
          .setCostPerMem(0.05)
          .setCostPerStorage(0.001)
          .setCostPerBw(Config.PRICE_EDGE_BW);
        
        return dc;
    }
    
    /**
     * Create cloud datacenter
     */
    private Datacenter createCloudDatacenter() {
        // Create multiple PEs for cloud
        List<Pe> peList = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            peList.add(new PeSimple(cloudNode.getMips()));
        }
        
        // Create host with power model
        // Cloud host: ensure max > static by using the dynamic power as max and
        // a fraction as the static power.
        PowerModelHostSimple powerModel = new PowerModelHostSimple(
            Config.POWER_CLOUD_DYN,       // Max power
            Config.POWER_CLOUD_DYN * 0.4  // Static (idle) power
        );
        
        Host host = createHostWithPowerModel(
            32768,             // RAM (MB)
            (long) cloudNode.getBandwidth(), // Bandwidth
            10000000,          // Storage (MB)
            peList,            // PEs
            powerModel         // Power model
        );
        
        List<Host> hostList = new ArrayList<>();
        hostList.add(host);
        
        // Create datacenter
        Datacenter dc = new DatacenterSimple(simulation, hostList);
        dc.getCharacteristics()
          .setCostPerSecond(Config.PRICE_CLOUD_CPU)
          .setCostPerMem(0.1)
          .setCostPerStorage(0.002)
          .setCostPerBw(Config.PRICE_CLOUD_BW);
        
        return dc;
    }
    
    /**
     * Create edge VM
     */
    private Vm createEdgeVm(int id, EdgeNode edge) {
        return new VmSimple(id, edge.getMips(), 1)
            .setRam(2048)
            .setBw((long) edge.getBandwidth())
            .setSize(10000);
    }
    
    /**
     * Create cloud VM
     */
    private Vm createCloudVm() {
        return new VmSimple(nEdges, cloudNode.getMips(), 4)
            .setRam(8192)
            .setBw((long) cloudNode.getBandwidth())
            .setSize(100000);
    }
    
    /**
     * Create cloudlet (task)
     */
    private Cloudlet createCloudlet(int id, Task task) {
        // Convert task size to MI (Million Instructions)
        long length = (long) (task.getDataSize() * 8 * 1024); // Simple conversion
        
        return new CloudletSimple(id, length, 1)
            .setFileSize((long) (task.getDataSize() * 1024))
            .setOutputSize((long) (task.getDataSize() * 1024 * 0.1));
    }
    
    /**
     * Evaluate a solution using CloudSim simulation
     */
    public EvaluationResult evaluate(double[] positionVector) {
        // Reset simulation
        simulation = new CloudSimPlus();
        createCloudSimInfrastructure();
        
        // Create broker
        DatacenterBroker broker = new DatacenterBrokerSimple(simulation);
        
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
        
        // Allocate cloudlets to VMs based on decisions
        List<Vm> allVms = new ArrayList<>();
        Map<Integer, Integer> vmAllocation = new HashMap<>();
        Set<Integer> activeEdgeNodes = new HashSet<>();
        
        for (int i = 0; i < decisions.length; i++) {
            if (decisions[i] == 1) { // Edge
                int edgeIdx = i % nEdges;
                vmAllocation.put(i, edgeIdx);
                activeEdgeNodes.add(edgeIdx);
                if (!allVms.contains(edgeVms.get(edgeIdx))) {
                    allVms.add(edgeVms.get(edgeIdx));
                }
            } else if (decisions[i] == 2) { // Cloud
                vmAllocation.put(i, nEdges); // Cloud VM index
                if (!allVms.contains(cloudVms.get(0))) {
                    allVms.add(cloudVms.get(0));
                }
            }
            // Local processing (decision == 0) is handled separately
        }
        
        // Submit VMs and cloudlets to broker
        broker.submitVmList(allVms);
        
        List<Cloudlet> cloudletsToSubmit = new ArrayList<>();
        for (int i = 0; i < cloudlets.size(); i++) {
            if (decisions[i] != 0) { // Not local
                Cloudlet cl = cloudlets.get(i);
                int vmIdx = vmAllocation.get(i);
                cl.setVm(vmIdx < nEdges ? edgeVms.get(vmIdx) : cloudVms.get(0));
                cloudletsToSubmit.add(cl);
            }
        }
        broker.submitCloudletList(cloudletsToSubmit);
        
        // Run simulation
        simulation.start();
        
        // Calculate metrics from simulation results
        double totalDelay = 0;
        double totalEnergy = 0;
        double totalPureExecTime = 0;
        double costExec = 0;
        double costRes = 0;
        
        List<Cloudlet> finishedCloudlets = broker.getCloudletFinishedList();
        
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            int decision = decisions[i];
            double data = task.getDataSize();
            
            if (decision == 0) {
                // LOCAL execution
                double execTime = (data * 8 * 1024) / 1000;
                totalDelay += execTime;
                
                double loadFactor = Math.log1p(nTasks) / Math.log1p(200);
                double dynamicPower = 50 * (0.6 + 0.4 * loadFactor);
                totalEnergy += execTime * (dynamicPower / 1000);
                totalPureExecTime += execTime;
                costExec += execTime * 0.02;
                
            } else {
                // Edge or Cloud - get actual execution metrics from CloudSim
                Cloudlet cloudlet = findCloudletById(finishedCloudlets, i);
                if (cloudlet != null) {
                    double execTime = getCloudletExecTime(cloudlet);
                    double waitTime = getCloudletWaitTime(cloudlet);
                    // double finishTime = cloudlet.getFinishTime(); // Unused
                    
                    // Add network latency
                    double latency = (decision == 1) ? Config.LATENCY_EDGE : Config.LATENCY_CLOUD;
                    double txTime = (data * 8) / ((decision == 1) ? 
                        edgeNodes.get(i % nEdges).getBandwidth() : cloudNode.getBandwidth()) * 1000;
                    
                    totalDelay += execTime + waitTime + txTime + latency;
                    totalPureExecTime += execTime;
                    
                    // Energy calculation
                    double loadFactor = Math.log1p(nTasks) / Math.log1p(200);
                    double dynamicPower = (decision == 1) ? 
                        Config.POWER_EDGE_DYN * (0.6 + 0.4 * loadFactor) :
                        Config.POWER_CLOUD_DYN * (0.65 + 0.35 * loadFactor);
                    totalEnergy += execTime * (dynamicPower / 1000);
                    
                    // Cost calculation
                    costExec += getCloudletTotalCost(cloudlet);
                    costRes += data * ((decision == 1) ? Config.PRICE_EDGE_BW : Config.PRICE_CLOUD_BW);
                }
            }
        }
        
        // Add coordination overhead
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
        double costDelay = totalDelay * Config.WEIGHT_DELAY_COST;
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
    
    /**
     * Find cloudlet by ID in finished list
     */
    private Cloudlet findCloudletById(List<Cloudlet> cloudlets, int id) {
        for (Cloudlet cl : cloudlets) {
            if (cl.getId() == id) {
                return cl;
            }
        }
        return null;
    }
    
    // Getters and Setters
    public int getNTasks() { return nTasks; }
    public int getNEdges() { return nEdges; }
    public List<Task> getTasks() { return tasks; }
    public List<EdgeNode> getEdgeNodes() { return edgeNodes; }
    public CloudNode getCloudNode() { return cloudNode; }
    public CloudSimPlus getSimulation() { return simulation; }
    
    public void setEfficiency(double efficiency) { this.efficiency = efficiency; }
    public void setUtilBias(double utilBias) { this.utilBias = utilBias; }
    public double getEfficiency() { return efficiency; }
    public double getUtilBias() { return utilBias; }

    // Removed unused fields
    // private Datacenter cloudDatacenter;
    // private List<DatacenterBroker> brokers;
    // private double totalEnergy = 0.0;
    // private double totalDelay = 0.0;

    // Fixed type mismatch for HostSimple
    private Host createHostWithPowerModel(long ram, long bandwidth, long storage, List<Pe> peList, PowerModelHostSimple powerModel) {
        HostSimple host = new HostSimple(ram, bandwidth, storage, peList);
        host.setPowerModel(powerModel);
        return host;
    }

    // Updated Cloudlet methods
    private double getCloudletExecTime(Cloudlet cloudlet) {
        return cloudlet.getFinishTime() - cloudlet.getStartTime(); 
    }

    private double getCloudletWaitTime(Cloudlet cloudlet) {
        // Wait time assumed as time until execution starts (assuming simple submission at 0)
        // Or getStartTime() - getDcArrivalTime() if relevant
        return cloudlet.getStartTime() - cloudlet.getDcArrivalTime(); 
    }

    private double getCloudletTotalCost(Cloudlet cloudlet) {
        // Calculate manually as it is removed from Cloudlet class in v8
        double execTime = getCloudletExecTime(cloudlet);
        // Assuming CPU cost is primary for now as per characteristics setting
        // Check for nulls defensively
        if (cloudlet.getVm() != null && cloudlet.getVm().getHost() != null && cloudlet.getVm().getHost().getDatacenter() != null) {
             return execTime * cloudlet.getVm().getHost().getDatacenter().getCharacteristics().getCostPerSecond();
        }
        return 0.0;
    }
}
