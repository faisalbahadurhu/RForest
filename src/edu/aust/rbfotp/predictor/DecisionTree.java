package edu.aust.rbfotp.predictor;

public class DecisionTree {
    private final TreeNode root;

    public DecisionTree(TreeNode root) {
        this.root = root;
    }

    public double predictProbability(RuntimeFeatures features) {
        return root.predictProbability(features);
    }
}
