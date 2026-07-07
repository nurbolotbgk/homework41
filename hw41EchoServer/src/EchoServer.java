import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class EchoServer {

    private final int port;

    private EchoServer(int port) {
        this.port = port;
    }

    public static EchoServer bindToServer(int port) {
        return new EchoServer(port);
    }

    public void run() {
        try (ServerSocket server = new ServerSocket(port)) {
          try (var clientSocket = server.accept()) {
                handle(clientSocket);
          }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handle(Socket socket) throws IOException {
        var input = socket.getInputStream();
        InputStreamReader isr = new InputStreamReader(input, "UTF-8");
        var sc = new Scanner(isr);

        var output = socket.getOutputStream();
        var writer = new PrintWriter(output);

        try (sc; writer) {
            while (true) {
                String message = sc.nextLine().strip();
                System.out.printf("Принято от клиента: %s%n", message);

                writer.write("Эхо: " + message);
                writer.write(System.lineSeparator());
                writer.flush();

                if ("bye".equalsIgnoreCase(message)) {
                    System.out.println("Bye Bye");
                    return;
                }
            }
        } catch (NoSuchElementException ex) {
            System.out.println("Client dropped connection!");
        }
    }
}
