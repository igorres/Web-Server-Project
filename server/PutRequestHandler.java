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

        try (InputStream inputStream = clientSocket.getInputStream();) {

            // inputStream.transferTo(fileOutputStream);

            // byte[] buffer = new byte[4096];
            // int totalRead = 0;

            // while (totalRead < contentLength) {
            // int remaining = contentLength - totalRead;
            // int bytesRead = inputStream.read(buffer, 0, Math.min(buffer.length,
            // remaining));

            // System.out.println("Bytes read: " + bytesRead);
            // System.out.println("Total read: " + totalRead);
            // System.out.println("Remaining: " + remaining);

            // if (bytesRead == -1)
            // break; // EOF

            // fileOutputStream.write(buffer, 0, bytesRead);
            // totalRead += bytesRead;
            // }

            // if (totalRead != contentLength) {
            // sendErrorResponse(outputStream, 400, "Incomplete File Upload");
            // return;
            // }

            System.out.println("📂 Writing file content (" + contentLength + " bytes)...");

            try (FileOutputStream fileOutputStream = new FileOutputStream(file, false)) {
                byte[] buffer = new byte[4096]; // 4KB buffer
                int totalRead = 0;

                // Read exactly contentLength bytes
                while (totalRead < contentLength) {
                    int remaining = contentLength - totalRead;
                    int bytesRead = inputStream.read(buffer, 0, Math.min(buffer.length, remaining));

                    System.out.println("Bytes read: " + bytesRead);

                    if (bytesRead == -1)
                        break; // Stop if EOF is reached unexpectedly

                    fileOutputStream.write(buffer, 0, bytesRead);
                    totalRead += bytesRead;
                    System.out.println("totalRead: " + totalRead);
                }

                if (totalRead != contentLength) {
                    sendErrorResponse(outputStream, 400, "Incomplete File Upload");
                    return;
                }

                fileOutputStream.flush();
            }
            System.out.println("✅ File uploaded successfully: " + file.getName());

            // Send success response
            String responseHeader = "HTTP/1.1 201 Created\r\n" +
                    "Content-Type: " + mimeTypes.getMimeTypeFromExtension(
                            file.getName().substring(file.getName().lastIndexOf('.') + 1))
                    + "\r\n" +
                    "Content-Length: " + file.length() + "\r\n" +
                    "Connection: close\r\n" +
                    "\r\n";

            outputStream.write(responseHeader.getBytes());
            outputStream.flush();
            outputStream.close();

        } catch (IOException e) {
            sendErrorResponse(outputStream, 500, "Server Error");
        }
    }
}
