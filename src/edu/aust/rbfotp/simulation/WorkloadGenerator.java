package edu.aust.rbfotp.simulation;

import edu.aust.rbfotp.config.SimulationConfig;
import edu.aust.rbfotp.core.Request;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates synthetic workload requests for quick Eclipse execution.
 * Replace this class with PoolRunner client input for real experiments.
 */
public class WorkloadGenerator {
    private final SimulationConfig config;
    private final Random random;
    private final String[] operations = {"read", "write", "compute", "io", "mixed"};

    public WorkloadGenerator(SimulationConfig config, long seed) {
        this.config = config;
        this.random = new Random(seed);
    }

    public List<Request> requestsForSecond(int second) {
        int rate = config.getBaseRequestsPerSecond();
        if (config.getBurstEverySeconds() > 0 && second > 0 && second % config.getBurstEverySeconds() == 0) {
            rate = config.getBurstRequestsPerSecond();
        }
        int jitter = random.nextInt(5) - 2;
        int count = Math.max(0, rate + jitter);
        List<Request> requests = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String operation = operations[random.nextInt(operations.length)];
            int serviceTime = serviceTimeFor(operation);
            requests.add(new Request(operation, serviceTime));
        }
        return requests;
    }

    private int serviceTimeFor(String operation) {
        int base = switch (operation) {
            case "read" -> 8;
            case "write" -> 14;
            case "compute" -> 26;
            case "io" -> 32;
            default -> 20;
        };
        int randomPart = random.nextInt(Math.max(2, config.getMaxServiceTimeMs() / 3));
        return Math.min(config.getMaxServiceTimeMs(), base + randomPart);
    }
}
