package server;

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

    public RequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        this.file = file;
        this.outputStream = outputStream;
        this.mimeTypes = mimeTypes;
    }

    public abstract void handleRequest(Socket clientSocket) throws IOException;

    protected void sendErrorResponse(OutputStream output, int statusCode, String statusMessage) throws IOException {
        String response = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
                "Content-Type: text/plain\r\n" +
                "Content-Length: " + statusMessage.length() + "\r\n" +
                "\r\n" +
                statusMessage;
        output.write(response.getBytes());
    }

    protected void sendFileResponse(OutputStream output, File file) throws IOException {
        String contentType = mimeTypes
                .getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1));
        byte[] fileContent = Files.readAllBytes(file.toPath());

        System.out.println("Content-Type: " + contentType);

        String responseHeader = "HTTP/1.1 200 OK\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + fileContent.length + "\r\n" +
                "\r\n";

        output.write(responseHeader.getBytes());
        output.write(fileContent);
    }
}
