package server.Requests;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import server.config.MimeTypes;

public class DeleteRequestHandler extends RequestHandler {

    // Initialize the handler with the given file, output stream, and MIME types
    public DeleteRequestHandler(File file, OutputStream outputStream, MimeTypes mimeType) {
        super(file, outputStream, mimeType);
    }

    // Handle the DELETE request
    // If the file does not exist, send a 404 Not Found response
    // If the file is a directory, send a 403 Forbidden response
    // If the file is successfully deleted, send a 204 No Content response
    // If the file is not deleted, send a 500 Internal Server Error response
    @Override
    public void handleRequest(Socket clientSocket) throws IOException {
        if (!file.exists()) {
            sendErrorResponse(outputStream, 404, "File not found");
            return;
        } else if (file.isDirectory()) {
            sendErrorResponse(outputStream, 403, "Forbidden");
            return;
        }
        if (file.delete()) {
            sendSuccessfulResponse(204, "NO CONTENT");
        } else if (!file.delete()) {
            sendErrorResponse(outputStream, 500, "File not deleted");
        }
    }
}
