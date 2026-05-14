package edu.aust.rbfotp.predictor;

public class SplitNode implements TreeNode {
    private final String featureName;
    private final double threshold;
    private final TreeNode left;
    private final TreeNode right;

    public SplitNode(String featureName, double threshold, TreeNode left, TreeNode right) {
        this.featureName = featureName;
        this.threshold = threshold;
        this.left = left;
        this.right = right;
    }

    @Override
    public double predictProbability(RuntimeFeatures features) {
        double value = features.get(featureName);
        if (value <= threshold) {
            return left.predictProbability(features);
        }
        return right.predictProbability(features);
    }
}
