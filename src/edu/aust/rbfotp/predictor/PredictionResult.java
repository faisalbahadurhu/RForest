package edu.aust.rbfotp.predictor;

public record PredictionResult(double overloadProbability, boolean predictedOverload) {
    public int predictedLabel() {
        return predictedOverload ? 1 : 0;
    }
}
