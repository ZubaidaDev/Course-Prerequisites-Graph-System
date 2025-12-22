/*
 * Course Prerequisites System
 * ---------------------------------------------------------
 * This application models university course dependencies using a 
 * Directed Graph to perform topological sorting and cycle detection.
 * * Developed for: CSC301 - Data Structures and Algorithms
 * Institution: Abu Dhabi University
 */

public class DirectedGraph<V> extends AbstractGraph<V> {
	
    @Override
    public boolean addEdge(int u, int v) {
        if (u >= 0 && u < getSize() && v >= 0 && v < getSize()) {
            if (!neighbors.get(u).contains(v)) {
                neighbors.get(u).add(v); // Directed edge from u to v
                return true;
            }
        }
        return false;
    }
}