package server;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import server.config.MimeTypes;

public class PutRequestHandler extends RequestHandler {

    int contentLength;

    public PutRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes, int contentLength) {
        super(file, outputStream, mimeTypes);
        this.contentLength = contentLength;
    }

    @Override
    public void handleRequest(Socket clientSocket) throws IOException {

        try (InputStream inputStream = clientSocket.getInputStream();
                FileOutputStream fileOutputStream = new FileOutputStream(file, false);) {

            byte[] buffer = new byte[contentLength];
            int bytesRead = inputStream.read(buffer, 0, contentLength);

            if (bytesRead > 0) {
                fileOutputStream.write(buffer, 0, bytesRead);
            }
            System.out.println("✅ File uploaded successfully: " + file.getName());

            sendSuccessfulResponse(201, "Created");

        } catch (IOException e) {
            sendErrorResponse(outputStream, 500, "Server Error");
        }
    }
}
