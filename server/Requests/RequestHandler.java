package server.Requests;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;

import server.config.MimeTypes;

public abstract class RequestHandler {

    protected final File file;
    protected final OutputStream outputStream;
    protected final MimeTypes mimeTypes;

    // Initialize the handler with the given file, output stream, and MIME types
    public RequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        this.file = file;
        this.outputStream = outputStream;
        this.mimeTypes = mimeTypes;
    }

    // Abstract method for handling the request
    public abstract void handleRequest(Socket clientSocket) throws IOException;

    // Helper function for sending an error response
    protected void sendErrorResponse(OutputStream output, int statusCode, String statusMessage) throws IOException {
        String response = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
                "Content-Type: text/plain\r\n" +
                "Content-Length: " + statusMessage.length() + "\r\n" +
                "Connection: close\r\n" + // Ensures client doesn't wait forever
                "Date: " + java.time.LocalDateTime.now() + "\r\n" +
                "\r\n" +
                statusMessage;
        output.write(response.getBytes());
    }

    // Helper function for sending a file response
    protected void sendFileResponse(OutputStream output, File file) throws IOException {
        String contentType = mimeTypes
                .getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1));
        byte[] fileContent = Files.readAllBytes(file.toPath());

        String responseHeader = "HTTP/1.1 200 OK\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + file.length() + "\r\n" + // Ensure correct file size
                "Connection: close\r\n" + // Ensures client doesn't wait forever
                "Date: " + java.time.LocalDateTime.now() + "\r\n" +
                "\r\n";

        output.write(responseHeader.getBytes());
        output.write(fileContent);
    }

    // Helper function for sending a successful response
    protected void sendSuccessfulResponse(int statusCode, String responseMessage) throws IOException {
        String response = "HTTP/1.1 " + statusCode + " " + responseMessage + "\r\n" +
                "Content-Type: text/plain\r\n" +
                "Content-Length: " + responseMessage.length() + "\r\n" +
                "Connection: close\r\n" + // Ensures client doesn't wait forever
                "Date: " + java.time.LocalDateTime.now() + "\r\n" +
                "\r\n" +
                responseMessage;
        outputStream.write(response.getBytes());
        outputStream.flush();
        outputStream.close();
    }
}
