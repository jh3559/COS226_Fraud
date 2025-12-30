import edu.princeton.cs.algs4.CC;
import edu.princeton.cs.algs4.Edge;
import edu.princeton.cs.algs4.EdgeWeightedGraph;
import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.KruskalMST;
import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.StdOut;

public class Clustering {
    // number of locations
    private final int m;
    // number of clusters
    private final int k;
    // store the index of the cluster that each location belongs to
    private int[] indices;

    // run the clustering algorithm and create the clusters
    public Clustering(Point2D[] locations, int k) {
        // argument validation
        nullCheck(locations);
        m = locations.length;
        if (k < 1 || k > m) {
            throw new IllegalArgumentException("k out of bounds");
        }

        this.k = k;
        EdgeWeightedGraph original = new EdgeWeightedGraph(m);
        for (int i = 0; i < m; i++) {
            for (int j = i + 1; j < m; j++) {   // add one edge between every two pts
                // use distanceSquaredTo for running time optimization
                double distsq = locations[i].distanceSquaredTo(locations[j]);
                Edge current = new Edge(i, j, distsq);
                original.addEdge(current);
            }
        }

        KruskalMST tree = new KruskalMST(original);
        Graph cluster = new Graph(m);

        int count = 0;
        for (Edge current : tree.edges()) { // Kruskal iterates in ascending order
            if (count == m - k) break;  // exclude the k longest edges to form clusters
            int v = current.either();
            cluster.addEdge(v, current.other(v));
            count++;
        }

        CC components = new CC(cluster);    // use CC to find clusters
        indices = new int[m];
        for (int i = 0; i < m; i++) {
            indices[i] = components.id(i);  // record the cluster id in array
        }
    }

    // helper method that makes sure input is not null
    private static void nullCheck(Object input) {
        if (input == null) throw new IllegalArgumentException("null argument");
    }

    // return the cluster of the ith point
    public int clusterOf(int i) {
        if (i < 0 || i > m - 1) {
            throw new IllegalArgumentException("index out of bounds");
        }
        return indices[i];  // read the cluster directly from the array
    }

    // use the clusters to reduce the dimensions of an input
    public int[] reduceDimensions(int[] input) {
        // argument validation
        nullCheck(input);
        if (input.length != m) {
            throw new IllegalArgumentException("length not equal to m");
        }

        int[] result = new int[k];  // output has dimension of k
        for (int i = 0; i < m; i++) {
            // increment the cluster a pt belongs to by its value
            result[clusterOf(i)] += input[i];
        }
        return result;
    }

    // unit testing (required)
    public static void main(String[] args) {
        In input = new In("princeton_locations.txt");
        Point2D[] data = new Point2D[input.readInt()];
        for (int i = 0; i < data.length; i++) {
            double x = input.readDouble();
            double y = input.readDouble();
            data[i] = new Point2D(x, y);
        }
        Clustering test = new Clustering(data, 5);
        StdOut.println("Test 1: clusterOf()---should print 3");
        StdOut.println("Test 1: clusterOf()---      prints " + test.clusterOf(12));
        StdOut.println("Test 2: reduceDimensions()---should print 5 26 24 39 7");
        StdOut.print("Test 2: reduceDimensions()---      prints ");
        int[] in = { 5, 6, 7, 0, 6, 7, 5, 6, 7, 0, 6, 7, 0, 6, 7, 0, 6, 7, 0, 6, 7 };
        for (int i : test.reduceDimensions(in)) {
            StdOut.print(i);
            StdOut.print(" ");
        }
        StdOut.println();
    }
}
