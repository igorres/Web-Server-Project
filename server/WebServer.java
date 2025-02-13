package server;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.*;
import java.nio.file.Files;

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
                OutputStream output = clientSocket.getOutputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(input));) {

            System.out.println("Connection established");

            String request = bufferedReader.readLine();
            if (request == null) {
                return;
            }

            System.out.println("Request: " + request);
            String[] requestTokens = request.split(" ");
            if (requestTokens.length < 2 || (!requestTokens[0].equals("GET"))) {
                sendErrorResponse(output, 400, "Bad Request");
            }

            String method = requestTokens[0];
            System.out.println("Method: " + method);
            String pathToFile = requestTokens[1];
            System.out.println("Path to file: " + pathToFile);

            String filePath = documentRoot + pathToFile;
            File file = new File(filePath);

            if (!file.exists() || file.isDirectory()) {
                sendErrorResponse(output, 404, "Not Found");
                return;
            }

            sendFileResponse(output, file);

            // while (!(line = bufferedReader.readLine()).isEmpty()) {
            // System.out.println("Header: " + line);
            // }

        } catch (Exception e) {
            System.err.println("Error handling request: " + e.getMessage());
        } finally {
            clientSocket.close();
        }
    }

    private void sendErrorResponse(OutputStream output, int statusCode, String statusMessage) throws IOException {
        String response = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
                "Content-Type: text/plain\r\n" +
                "Content-Length: " + statusMessage.length() + "\r\n" +
                "\r\n" +
                statusMessage;
        output.write(response.getBytes());
    }

    private void sendFileResponse(OutputStream output, File file) throws IOException {
        String contentType = mimeTypes.getMimeTypeFromExtension(file.getName());
        byte[] fileContent = Files.readAllBytes(file.toPath());

        String responseHeader = "HTTP/1.1 200 OK\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + fileContent.length + "\r\n" +
                "\r\n";

        output.write(responseHeader.getBytes());
    }

    @Override
    public void close() throws Exception {
        this.serverSocket.close();
    }
}