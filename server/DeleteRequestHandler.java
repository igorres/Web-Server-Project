package server;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import server.config.MimeTypes;

public class DeleteRequestHandler extends RequestHandler {

    public DeleteRequestHandler(File file, OutputStream outputStream, MimeTypes mimeType) {
        super(file, outputStream, mimeType);
    }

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
            String responseHeader = "HTTP/1.1 204 NO CONTENT\r\n" +
                    "Content-Type: "
                    + mimeTypes.getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1))
                    + "\r\n";
            outputStream.write(responseHeader.getBytes());
        } else if (!file.delete()) {
            sendErrorResponse(outputStream, 500, "File not deleted");
        }
    }
}
