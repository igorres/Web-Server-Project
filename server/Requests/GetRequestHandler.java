package server.Requests;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

import server.config.MimeTypes;

public class GetRequestHandler extends RequestHandler {

    // Initialize the handler with the given file, output stream, and MIME types
    public GetRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        super(file, outputStream, mimeTypes);
    }

    // Handle the GET request
    // If the file does not exist, send a 404 Not Found response
    // If the file is a directory, send a 403 Forbidden response
    // Otherwise, send the file contents as a response
    @Override
    public void handleRequest(Socket clientSocket) throws IOException {
        if (!file.exists()) {
            sendErrorResponse(outputStream, 404, "Not Found");
            return;
        } else if (file.isDirectory()) {
            sendErrorResponse(outputStream, 403, "Forbidden");
            return;
        }
        sendFileResponse(outputStream, file);
    }

}
