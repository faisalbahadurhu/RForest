package edu.aust.rbfotp;

import edu.aust.rbfotp.config.SimulationConfig;
import edu.aust.rbfotp.core.Counter;
import edu.aust.rbfotp.core.RbfotpEngine;
import edu.aust.rbfotp.simulation.WorkloadGenerator;

/**
 * Eclipse launch class for the Random-Forest-based overload-aware FOTP project.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        SimulationConfig config = SimulationConfig.defaultConfig();
        WorkloadGenerator generator = new WorkloadGenerator(config, 42L);

        try (RbfotpEngine engine = new RbfotpEngine(config)) {
            for (int second = 1; second <= config.getSimulationSeconds(); second++) {
                engine.processSecond(second, generator.requestsForSecond(second));
                Thread.sleep(25L); // fast simulation tick, not real-time seconds
            }

            // Let active workers finish so the summary is meaningful.
            Thread.sleep(1500L);
            Counter counter = engine.getCounter();
            System.out.println("RBFOTP simulation completed.");
            System.out.println("Received : " + counter.received());
            System.out.println("Accepted : " + counter.accepted());
            System.out.println("Throttled: " + counter.throttled());
            System.out.println("Rejected : " + counter.rejected());
            System.out.println("Completed: " + counter.completed());
            System.out.println("RF predictor log written to: " + config.getPredictorLogPath().toAbsolutePath());
        }
    }
}
