package server.Requests;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

import server.config.MimeTypes;

public class HeadRequestHandler extends RequestHandler {

    // Initialize the handler with the given file, output stream, and MIME types
    public HeadRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        super(file, outputStream, mimeTypes);
    }

    // Handle the HEAD request
    @Override
    public void handleRequest(Socket clientSocket) throws IOException {
        // A check to see if the file exists but does not send a file just the headers.
        if (!file.exists()) {
            sendErrorResponse(outputStream, 404, "Not Found");
            return;
        } else if (file.isDirectory()) {
            sendErrorResponse(outputStream, 403, "Forbidden");
            return;
        }

        sendSuccessfulResponse(200, "OK");
    }

}
