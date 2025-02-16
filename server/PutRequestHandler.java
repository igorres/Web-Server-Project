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

        try (InputStream inputStream = clientSocket.getInputStream();
             FileOutputStream fileOutputStream = new FileOutputStream(file, false)) { //false for overwrite

            inputStream.transferTo(fileOutputStream);

            String responseHeader = "HTTP/1.1 201 Created\r\n" +
                    "Content-Type: "
                    + mimeTypes.getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1))
                    + "\r\n" +
                    "Content-Length: " + file.length() + "\r\n" +
                    "\r\n";
            outputStream.write(responseHeader.getBytes());
        } catch (IOException e) {
            sendErrorResponse(outputStream, 500, "Server Error");
        }
    }
}
