import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.LinkedList;
import java.util.Random;

public class MyServer {

    public static void main(String[] args)  throws IOException {
        int breadth = 2;
        int depth = 15;
        int vertices = (1 - (int)Math.pow(breadth, depth)) / (1 - breadth);

        boolean[][] edges = new boolean[vertices][vertices];

        for (int i = 0; i < vertices - (int) Math.pow(breadth, depth - 1); i++) {
            for (int j = 1; j <= breadth; j++) {
                edges[i][i * breadth + j] = edges[i * breadth + j][i] = true;
            }
        }

        Random random = new Random();

        for (int i = 0 ; i < 1_000_000; i++) {
            edges[random.nextInt(vertices)][random.nextInt(vertices)] = true;
        }

        System.out.println("Ready");

        try (ServerSocket server = new ServerSocket(8080)) {
            Socket socket = server.accept();

            DataInputStream is = new DataInputStream(socket.getInputStream());
            PrintWriter os = new PrintWriter(socket.getOutputStream(), true);

            os.println("Connected");

            os.println("Enter the number of threads: ");
            int poolSize = is.readInt();

            os.println("Enter the number of the vertex from which to start the search: ");
            int start = is.readInt();
            os.println("Enter the number of the vertex to search: ");
            int key = is.readInt();

            Graph g = new Graph(vertices, edges, poolSize, key);

            LinkedList<Integer> path1 = g.BFS(start, os);
            LinkedList<Integer> path2 = g.parallelBFS(start, os);

            socket.close();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
