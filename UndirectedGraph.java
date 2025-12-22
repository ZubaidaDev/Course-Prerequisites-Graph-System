/*
 * Course Prerequisites System
 * ---------------------------------------------------------
 * This application models university course dependencies using a 
 * Directed Graph to perform topological sorting and cycle detection.
 * * Developed for: CSC301 - Data Structures and Algorithms
 * Institution: Abu Dhabi University
 */

public class UndirectedGraph<V> extends AbstractGraph<V> {
    @Override
    public boolean addEdge(int u, int v) {
        if (u >= 0 && u < getSize() && v >= 0 && v < getSize()) {
            if (!neighbors.get(u).contains(v)) {
                neighbors.get(u).add(v);
                neighbors.get(v).add(u); // Undirected edge between u and v
                return true;
            }
        }
        return false;
    }
}
