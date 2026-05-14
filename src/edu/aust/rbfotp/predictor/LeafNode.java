package edu.aust.rbfotp.predictor;

public class LeafNode implements TreeNode {
    private final double probability;

    public LeafNode(double probability) {
        this.probability = Math.max(0.0, Math.min(1.0, probability));
    }

    @Override
    public double predictProbability(RuntimeFeatures features) {
        return probability;
    }
}
