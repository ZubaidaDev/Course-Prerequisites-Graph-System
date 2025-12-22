/*
 * Course Prerequisites System
 * ---------------------------------------------------------
 * This application models university course dependencies using a 
 * Directed Graph to perform topological sorting and cycle detection.
 * * Developed for: CSC301 - Data Structures and Algorithms
 * Institution: Abu Dhabi University
 */
 
import java.util.List;

public interface Graph<V> {
    int getSize();
    List<V> getVertices();
    V getVertex(int index);
    int getIndex(V v);
    List<Integer> getNeighbors(int index);
    int getDegree(int index);
    void printEdges();
    void clear();
    boolean addVertex(V v);
    boolean addEdge(int u, int v);
    AbstractGraph<V>.Tree dfs(int v);
    AbstractGraph<V>.Tree bfs(int v);
}