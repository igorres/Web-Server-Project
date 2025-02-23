package server;

import java.io.*;
import java.net.Socket;

import server.config.MimeTypes;

public class PutRequestHandler extends RequestHandler {

    public PutRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        super(file, outputStream, mimeTypes);
    }

    @Override
    public void handleRequest(Socket clientSocket) throws IOException {

        try {
            System.out.println("Requested file path " + file.getPath());

            File parentDir = file.getParentFile();
            if (!parentDir.exists() && parentDir != null) {
                parentDir.mkdirs();
                System.out.println("Parent directory created: " + parentDir.getPath());
            } else{
                System.out.println("Parent directory already exists: " + parentDir.getPath());
            }

            try (InputStream inputStream = clientSocket.getInputStream();
                 OutputStream fileOutputStream = new FileOutputStream(file, false)) { //false for overwrite
                System.out.println("About to read from buffer");
/*
                byte[] buffer = new byte[4096];
                int bytesRead;
                long totalBytesRead = 0;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    fileOutputStream.write(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;
                }
                System.out.println("Total bytes read: " + totalBytesRead);
*/

                long startTime = System.currentTimeMillis();
                inputStream.transferTo(fileOutputStream);
                long endTime = System.currentTimeMillis();
                System.out.println("Time taken to write file successfully: " + (endTime - startTime) + "ms.");

                String responseHeader = "HTTP/1.1 201 Created\r\n" +
                        "Content-Type: "
                        + mimeTypes.getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1))
                        + "\r\n" +
                        "Content-Length: " + file.length() + "\r\n" +
                        "\r\n";
                outputStream.write(responseHeader.getBytes());
            } catch (IOException e) {
                System.out.println("Error during PUT 2nd try handling: " + e.getMessage());
                sendErrorResponse(outputStream, 500, "Server Error");
            }
        } catch (IOException e) {
            System.out.println("Error during PUT 1st try handling: " + e.getMessage());
        }
    }
}
