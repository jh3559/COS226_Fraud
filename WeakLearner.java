import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.StdOut;

import java.util.Arrays;

public class WeakLearner {
    private int d;    // which entry in an input array gets compared
    private int v;    // the reference value being compared to
    private int sign;   // if less than or equal to value, the sign is this number
    private final int totaldim;  // the number of total dimensions there is

    // train the weak learner
    public WeakLearner(int[][] input, double[] weights, int[] labels) {
        // argument validation
        nullCheck(input);
        nullCheck(weights);
        nullCheck(labels);
        labelsCheck(labels);    // all binary?
        weightsCheck(weights);  // all non-negative?
        if (input.length != weights.length || input.length != labels.length) {
            throw new IllegalArgumentException("lengths not compatible");
        }

        totaldim = input[0].length;
        double max = 0.0;   // keep track of the best weight calculation
        for (int sine = 0; sine < 2; sine++) {   // test two different signs (sines)
            for (int dim = 0; dim < totaldim; dim++) {    // test all dimensions
                max = oneDim(input, dim, weights, labels, sine, max);
            }
        }
    }

    // reorganize every iteration into a private method for better modularity
    private double oneDim(int[][] in, int dim, double[] w, int[] lb, int s, double m) {
        int n = in.length;  // record number of points

        // set up the sort, every Point2D object is in the form of
        // (dim-coordinate, array index)
        Point2D[] points = new Point2D[in.length];
        for (int i = 0; i < n; i++) {
            points[i] = new Point2D(in[i][dim], i);
        }

        Arrays.sort(points, Point2D.X_ORDER);   // sort based on the coordinate

        double weight = 0.0;    // keep track of current calculated weight
        // initialize weight as if value is -infinity, ready to sweep across
        for (int i = 0; i < n; i++) {
            if (lb[i] != s) weight += w[i];
        }

        // iterate through all points
        for (int i = 0; i < n; i++) {
            int index = (int) points[i].y();
            if (lb[index] == s) {    // update weight for every pt encountered
                weight += w[index]; // switching from wrong to right, add
            }
            else {
                weight -= w[index]; // switching from right to wrong, subtract
            }

            if (weight > m) {   // potential update if weight greater than max

                // if the next point has a different coordinate, the update of this
                // coordinate is done, compare with current max and update variables
                // (or if at the end of the array)
                if (i == n - 1 || points[i + 1].x() != points[i].x()) {
                    m = weight;
                    this.sign = s;
                    this.d = dim;
                    v = (int) points[i].x();
                }
            }
        }
        return m; // used to update max outside of this method
    }

    // return the prediction of the learner for a new sample
    public int predict(int[] sample) {
        // argument validation
        nullCheck(sample);
        if (sample.length != totaldim) {
            throw new IllegalArgumentException("dimensions incompatible");
        }

        if (sample[d] <= v) {   // less or equal to condition
            return sign;
        }
        else {
            return 1 - sign;  // return the other value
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

    // helper method that checks if all weights are non-negative
    private static void weightsCheck(double[] weights) {
        for (double i : weights) {
            if (i < 0) throw new IllegalArgumentException("negative weight");
        }
    }

    // return the dimension the learner uses to separate the data
    public int dimensionPredictor() {
        return d;
    }

    // return the val the learner uses to separate the data
    public int valuePredictor() {
        return v;
    }

    // return the sign the learner uses to separate the data
    public int signPredictor() {
        return sign;
    }

    // unit testing (required)
    public static void main(String[] args) {
        In datafile = new In(args[0]);

        int n = datafile.readInt();
        int k = datafile.readInt();

        int[][] input = new int[n][k];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < k; j++) {
                input[i][j] = datafile.readInt();
            }
        }

        int[] labels = new int[n];
        for (int i = 0; i < n; i++) {
            labels[i] = datafile.readInt();
        }

        double[] weights = new double[n];
        for (int i = 0; i < n; i++) {
            weights[i] = datafile.readDouble();
        }

        WeakLearner weakLearner = new WeakLearner(input, weights, labels);
        StdOut.println("Please refer to related files");
        StdOut.printf("vp = %d, dp = %d, sp = %d\n", weakLearner.valuePredictor(),
                      weakLearner.dimensionPredictor(), weakLearner.signPredictor());
        int[] test1 = { 1, 1 };
        StdOut.println("Please refer to checklist for these predictions");
        StdOut.println("prediction for (1, 1): " + weakLearner.predict(test1));
        int[] test2 = { 6, 6 };
        StdOut.println("prediction for (6, 6): " + weakLearner.predict(test2));
    }
}
