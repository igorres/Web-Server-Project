package server.Requests;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

import server.config.MimeTypes;

public class HeadRequestHandler extends RequestHandler {

    public HeadRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        super(file, outputStream, mimeTypes);
    }

    @Override
    public void handleRequest(Socket clientSocket) throws IOException {
        if (!file.exists()) {
            sendErrorResponse(outputStream, 404, "Not Found");
            return;
        } else if (file.isDirectory()) {
            sendErrorResponse(outputStream, 403, "Forbidden");
            return;
        }

        String responseHeader = "HTTP/1.1 200 OK\r\n" +
                "Content-Type: "
                + mimeTypes.getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1))
                + "\r\n" +
                "Content-Length: " + file.length() + "\r\n" +
                "\r\n";
        outputStream.write(responseHeader.getBytes());
    }

}
