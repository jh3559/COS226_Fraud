import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.StdOut;

public class BoostingAlgorithm {
    private Node start; // the beginning of the linked list
    private final Clustering clusters;    // reduce dimension by forming clusters
    private double[] weights;   //  weights of all entries
    private final int[] labels;   //  labels of all points
    private final int[][] input; //   all data points in training
    private final int n;  // number of data points

    private class Node {    // standard linked list implementation
        private WeakLearner learner;    // this WeakLearner
        private Node next;  // next in the linked list
    }

    // create the clusters and initialize your data structures
    public BoostingAlgorithm(int[][] input, int[] labels, Point2D[] locations, int k) {
        // argument validation
        nullCheck(input);
        nullCheck(labels);
        nullCheck(locations);
        labelsCheck(labels);
        int m = input[0].length;
        n = input.length;
        if (n != labels.length || m != locations.length) {
            throw new IllegalArgumentException("lengths not compatible");
        }
        if (k < 1 || k > m) {
            throw new IllegalArgumentException("reduced dimension out of bounds");
        }

        clusters = new Clustering(locations, k);    // initialize clusters

        // iterate and copy input (first reduced) and labels arrays
        this.labels = new int[n];
        this.input = new int[n][k];
        for (int i = 0; i < n; i++) {
            this.labels[i] = labels[i];
            this.input[i] = clusters.reduceDimensions(input[i]);
        }

        // equally initialize all entries to 1/n
        weights = new double[n];
        for (int i = 0; i < n; i++) {
            weights[i] = 1.0 / n;
        }
    }

    // helper method that makes sure input is not null
    private static void nullCheck(Object input) {
        if (input == null) throw new IllegalArgumentException("null argument");
    }

    // helper method that checks if the entries are binary
    private static void labelsCheck(int[] labels) {
        for (int i : labels) {
            if (!(i == 0 || i == 1)) {
                throw new IllegalArgumentException("labels not binary");
            }
        }
    }

    // return the current weight of the ith point
    public double weightOf(int i) {
        return weights[i];
    }

    // apply one step of the boosting algorithm
    public void iterate() {
        // initialize new node to the beginning of the list
        WeakLearner currentlearner = new WeakLearner(input, weights, labels);
        Node newNode = new Node();
        newNode.learner = currentlearner;
        newNode.next = start;
        start = newNode;

        double totalWeight = 0.0;
        for (int i = 0; i < n; i++) {
            // predict using current weights and the new WeakLearner
            int prediction = currentlearner.predict(input[i]);
            if (labels[i] != prediction) {  // double weight if wrong
                weights[i] *= 2;
            }
            totalWeight += weights[i];
        }

        // normalize weights
        for (int i = 0; i < n; i++) {
            weights[i] /= totalWeight;
        }
    }

    // return the prediction of the learner for a new sample
    public int predict(int[] sample) {
        int[] in = clusters.reduceDimensions(sample);   // refined input array

        int score = 0;  // keep track of majority opinion

        Node current = start;   // iterate through linked list
        while (current != null) {
            // increment scores based on every prediction
            if (current.learner.predict(in) == 1) score++;
            else score--;
            current = current.next;
        }
        if (score > 0) return 1;  // take majority, return 0 if tied
        else return 0;
    }

    // unit testing (required)
    public static void main(String[] args) {
        // read in the terms from a file
        DataSet training = new DataSet(args[0]);
        DataSet testing = new DataSet(args[1]);
        int k = Integer.parseInt(args[2]);
        int numOfIterations = Integer.parseInt(args[3]);

        int[][] trainingInput = training.getInput();
        int[][] testingInput = testing.getInput();
        int[] trainingLabels = training.getLabels();
        int[] testingLabels = testing.getLabels();
        Point2D[] trainingLocations = training.getLocations();

        // train the model
        BoostingAlgorithm model = new BoostingAlgorithm(trainingInput, trainingLabels,
                                                        trainingLocations, k);
        for (int t = 0; t < numOfIterations; t++)
            model.iterate();

        // calculate the training data set accuracy
        double trainingAccuracy = 0;
        for (int i = 0; i < training.getN(); i++)
            if (model.predict(trainingInput[i]) == trainingLabels[i])
                trainingAccuracy += 1;
        trainingAccuracy /= training.getN();

        // calculate the test data set accuracy
        double testAccuracy = 0;
        for (int i = 0; i < testing.getN(); i++)
            if (model.predict(testingInput[i]) == testingLabels[i])
                testAccuracy += 1;
        testAccuracy /= testing.getN();

        StdOut.println("Training accuracy of model: " + trainingAccuracy);
        StdOut.println("Test accuracy of model: " + testAccuracy);
        StdOut.println("Test 1: weightOf()---prints total, should be close to 1");
        double total = 0.0;
        for (int i = 0; i < model.n; i++) {
            total += model.weightOf(i);
        }
        StdOut.println(total);
    }
}
