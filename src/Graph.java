import java.io.PrintWriter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Graph {
    private final int numVertices;
    public int key; // The element we are looking for in the graph. It can be modified from outside the class
    private final boolean[][] edges; // adjacency matrix
    private AtomicBoolean[] visited; // Notifying which nodes have been visited to avoid cycles
    private final ExecutorService pool;
    private final int poolSize;
    private final Semaphore semaphore;

    private class Searcher extends Thread {
        LinkedList<Integer> path;
        Queue<LinkedList<Integer>> queue;
        public static AtomicInteger stillWorking =  new AtomicInteger(0);

        Searcher(LinkedList<Integer> path, Queue<LinkedList<Integer>> queue) {
            this.path = path;
            this.queue = queue;
        }

        @Override
        public void run() {
            singleLevelBFS(path, queue);
            if (stillWorking.decrementAndGet() == 0) {
                semaphore.release();
            }
        }
    }

    public Graph(int numVertices, boolean[][] edges, int poolSize, int key) {
        this.numVertices = numVertices;
        this.edges = edges;
        this.visited = new AtomicBoolean[this.numVertices];
        for (int i = 0; i < this.numVertices; i++) {
            this.visited[i] = new AtomicBoolean(false);
        }
        this.poolSize = poolSize;
        this.key = key;
        pool = Executors.newFixedThreadPool(poolSize);
        semaphore = new Semaphore(0);
    }

    // Single thread BFS
    public LinkedList<Integer> BFS(int start, PrintWriter out) {
        long startTime = System.nanoTime();

        LinkedList<LinkedList<Integer>> front = new LinkedList<>();
        LinkedList<Integer> currentPath = new LinkedList<>();
        currentPath.add(start);
        visited[start].set(true);

        if (start == key) return currentPath;
        singleLevelBFS(currentPath, front);

        while (!front.isEmpty()) {
            currentPath.clear();
            currentPath.addAll(front.poll());

            int next = currentPath.getLast();

            if (next == key) {
                for (int i = 0; i < numVertices; i++) {
                    visited[i].set(false);
                }

                long endTime = System.nanoTime();
                out.println("Time for single thread BFS: " + (double)(endTime - startTime)/(1_000_000) + "ms");
                out.println(currentPath);

                return currentPath;
            }

            singleLevelBFS(currentPath, front);
        }

        for (int i = 0; i < numVertices; i++) {
            visited[i].set(false);
        }

        long endTime = System.nanoTime();
        out.println("Time for single thread BFS: " + (double)(endTime - startTime)/(1_000_000) + "ms");
        out.println(new LinkedList<>());

        return new LinkedList<>();
    }


    public void singleLevelBFS(LinkedList<Integer> path, Queue<LinkedList<Integer>> nextFront) {
        if (path.isEmpty()) {
            return;
        }

        int lastVertex = path.getLast();

        for (int i = 0; i < numVertices; i++) {
            if (edges[lastVertex][i] && visited[i].compareAndSet(false, true)) {
                path.add(i);
                nextFront.add(new LinkedList<>(path));
                path.removeLast();
            }
        }
    }

    public LinkedList<Integer> parallelBFS(int start, PrintWriter out) throws InterruptedException {
        long startTime = System.nanoTime();

        LinkedList<Integer> shortestPath = new LinkedList<>();
        Queue<LinkedList<Integer>> front = new LinkedList<>();
        Queue<LinkedList<Integer>> nextFront = new LinkedBlockingQueue<>();

        visited[start].set(true);
        shortestPath.add(start);
        if (start == key) {
            return shortestPath;
        }

        front.add(new LinkedList<>(shortestPath));
        shortestPath.clear();

        while (!front.isEmpty()) {
            Searcher.stillWorking.set(front.size());

            while (!front.isEmpty()) {
                LinkedList<Integer> path = front.poll();
                pool.execute(new Searcher(path, nextFront));
            }

            semaphore.acquire();

            while (!nextFront.isEmpty()) {
                LinkedList<Integer> currentPath = nextFront.poll();
                if (currentPath.getLast() == key) {
                    shortestPath.addAll(currentPath);
                    nextFront.clear();
                    front.clear();
                    break;
                } else {
                    front.add(currentPath);
                }
            }
        }

        for (int j = 0; j < numVertices; j++) {
            visited[j].set(false);
        }

        long endTime = System.nanoTime();
        out.println("Time for " + poolSize + " threads BFS: " + (double)(endTime - startTime)/(1_000_000) + "ms");
        out.println(shortestPath);

        pool.shutdown();
        return shortestPath;
    }
}
