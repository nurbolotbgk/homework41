import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class EchoClient {
    private final int port;
    private final String host;

    private EchoClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public static EchoClient connectTo(int port) {
        String localHost = "127.0.0.1";
        return new EchoClient(localHost, port);
    }

    public void run() {
        System.out.printf("Напиши bye, чтобы выйти%n%n%n");
        try (Socket socket = new Socket(host, port)) {
            Scanner sc = new Scanner(System.in, "UTF-8");
            var output = socket.getOutputStream();
            var writer = new PrintWriter(output);
            var input = socket.getInputStream();
            InputStreamReader isr = new InputStreamReader(input, "UTF-8");
            Scanner serverScanner = new Scanner(isr);
            try (sc; writer; serverScanner) {
                while (true) {
                    String message = sc.nextLine();
                    writer.write(message);
                    writer.write(System.lineSeparator());
                    writer.flush();
                    String serverMessage = serverScanner.nextLine();
                    System.out.println("Ответ от сервера: " + serverMessage);
                    if ("bye".equalsIgnoreCase(message)) {
                        return;
                    }
                }
            }
        } catch (NoSuchElementException ex) {
            System.out.println("Соед прервано!%n");
        } catch (IOException e) {
            System.out.printf("Нет возможности подключиться к %s, %s", host, port);
        }
    }
}
