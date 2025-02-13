package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.*;

import server.config.MimeTypes;

public class WebServer implements AutoCloseable {

    private ServerSocket serverSocket;
    private final String documentRoot;
    private final MimeTypes mimeTypes;

    public static void main(String[] args) throws NumberFormatException, Exception {
        if (args.length != 2) {
            System.err.println("usage: java WebServer <port number> <document root>");
            System.exit(1);
        }

        try (WebServer server = new WebServer(
                Integer.parseInt(args[0]),
                args[1], MimeTypes.getDefault())) {
            server.listen();
        }
    }

    public WebServer(int port, String documentRoot, MimeTypes mimeTypes) throws IOException {
        this.documentRoot = documentRoot;
        this.mimeTypes = mimeTypes;
        this.serverSocket = new ServerSocket(port);

        System.out.println("Server started on port " + port);
    }

    /**
     * After the webserver instance is constructed, this method will be
     * called to begin listening for requestd
     */
    public void listen() {

        // Feel free to change this logic
        while (true) {
            // Handle a request
            try {
                Socket clientSocket = serverSocket.accept();
                handleRequest(clientSocket);

            } catch (IOException e) {
                System.err.println("Error handling request: " + e.getMessage());
            }
        }
    }

    public void handleRequest(Socket clientSocket) throws IOException {
        try (
                InputStream input = clientSocket.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(input));) {

            System.out.println("Connection established");

            String line;
            while (!(line = bufferedReader.readLine()).isEmpty()) {
                System.out.println("Header: " + line);
            }

        } catch (Exception e) {
            System.err.println("Error handling request: " + e.getMessage());
        } finally {
            clientSocket.close();
        }
    }

    @Override
    public void close() throws Exception {
        this.serverSocket.close();
    }
}