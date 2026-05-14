package edu.aust.rbfotp.control;

import edu.aust.rbfotp.config.SimulationConfig;
import edu.aust.rbfotp.predictor.PredictionResult;

/**
 * Admission controller that converts RF overload probability into accept,
 * throttle, or reject decisions.
 */
public class AdaptiveAdmissionController {
    private final double throttleThreshold;
    private final double rejectThreshold;

    public AdaptiveAdmissionController(SimulationConfig config) {
        this.throttleThreshold = config.getThrottleProbabilityThreshold();
        this.rejectThreshold = config.getRejectProbabilityThreshold();
    }

    public AdmissionDecision decide(PredictionResult prediction) {
        double probability = prediction.overloadProbability();
        if (probability >= rejectThreshold) {
            return AdmissionDecision.REJECT;
        }
        if (probability >= throttleThreshold) {
            return AdmissionDecision.THROTTLE;
        }
        return AdmissionDecision.ACCEPT;
    }
}
