package server;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import server.Requests.DeleteRequestHandler;
import server.Requests.GetRequestHandler;
import server.Requests.HeadRequestHandler;
import server.Requests.PutRequestHandler;
import server.Requests.RequestHandler;
import server.config.MimeTypes;

public class WebServer implements AutoCloseable {

    private ServerSocket serverSocket;
    private final String documentRoot;
    private final MimeTypes mimeTypes;
    private final AuthHandler authHandler;
    private final ExecutorService threadPool;

    public static void main(String[] args) throws Exception {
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
        this.authHandler = new AuthHandler();
        this.threadPool = Executors.newFixedThreadPool(100); // Hard coded 100,maybe something else would be best

        System.out.println("Server started on port " + port);
    }

    public void listen() {
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                threadPool.submit(() -> {
                    try {
                        handleRequest(clientSocket);
                    } catch (IOException e) {
                        System.err.println("Error while handling request: " + e.getMessage());
                    }
                });
            } catch (IOException e) {
                System.err.println("Error handling request: " + e.getMessage());
            }
        }
    }

    public void handleRequest(Socket clientSocket) throws IOException {
        try (
                InputStream input = clientSocket.getInputStream();
                OutputStream output = clientSocket.getOutputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
            System.out.println("Connection established");

            // Read the request line
            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }
            System.out.println("[" + Thread.currentThread().getName() + "] Request: " + requestLine);

            // Separate the request into tokens
            String[] requestTokens = requestLine.split(" ");
            if (requestTokens.length < 2) {
                new RequestHandler(null, output, mimeTypes) {
                    @Override
                    public void handleRequest(Socket clientSocket) throws IOException {
                        sendErrorResponse(output, 400, "Bad Request");
                    }
                }.handleRequest(clientSocket);
                return;
            }

            // Extract the method and path from the request
            String method = requestTokens[0];
            String pathToFile = requestTokens[1];
            System.out.println("[" + Thread.currentThread().getName() + "] Method: " + method);
            System.out.println("[" + Thread.currentThread().getName() + "] Path to file: " + pathToFile);

            // Read all the headers
            int contentLength = 0;
            String header;
            String authHeader = null;
            while ((header = reader.readLine()) != null && !header.isEmpty()) {
                System.out.println("Header: " + header);
                if (header.startsWith("Content-Length:")) {
                    contentLength = Integer.parseInt(header.substring(15).trim());
                }
                if (header.startsWith("Authorization:")) {
                    authHeader = header.substring(15).trim(); // 15 for the length of the encoded auth
                }
            }
            System.out.println("[" + Thread.currentThread().getName() + "] Content-Length: " + contentLength);

            if (pathToFile.equals("/")) {
                pathToFile = "/index.html";
            }

            // Determine the file path
            String filePath = documentRoot + pathToFile;
            File file = new File(filePath);

            // Authentication check
            System.out.println("[" + Thread.currentThread().getName() + "] Auth Check");
            if (!authHandler.authenticate(clientSocket, file, authHeader)) {
                return;
            }

            // Dispatch to the proper handler using the same BufferedInputStream for reading
            // anybody data.
            RequestHandler requestHandler;
            switch (method) {
                case "GET":
                    requestHandler = new GetRequestHandler(file, output, mimeTypes);
                    break;
                case "HEAD":
                    requestHandler = new HeadRequestHandler(file, output, mimeTypes);
                    break;
                case "PUT":
                    requestHandler = new PutRequestHandler(file, output, mimeTypes, contentLength, reader);
                    break;
                case "DELETE":
                    requestHandler = new DeleteRequestHandler(file, output, mimeTypes);
                    break;
                default:
                    new RequestHandler(file, output, mimeTypes) {
                        @Override
                        public void handleRequest(Socket clientSocket) throws IOException {
                            sendErrorResponse(output, 405, "Method Not Allowed");
                        }
                    }.handleRequest(clientSocket);
                    return;
            }
            requestHandler.handleRequest(clientSocket);
        } catch (Exception e) {
            System.err.println("Error handling request: " + e.getMessage());
        } finally {
            clientSocket.close();
        }
    }

    @Override
    public void close() throws Exception {
        this.serverSocket.close();
        threadPool.shutdown();
    }
}
