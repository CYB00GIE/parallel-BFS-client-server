import java.io.*;
import java.net.Socket;
import java.util.Random;
import java.util.Scanner;

import static java.lang.Thread.sleep;

public class MyClient {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        try (Socket socket = new Socket("localhost", 8080)) {
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println(in.readLine());

            System.out.println(in.readLine());
            out.writeInt(scanner.nextInt());

            System.out.println(in.readLine());
            out.writeInt(scanner.nextInt());
            System.out.println(in.readLine());
            out.writeInt(scanner.nextInt());

            System.out.println(in.readLine());
            System.out.println(in.readLine());
            System.out.println(in.readLine());
            System.out.println(in.readLine());

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }

    }
}
