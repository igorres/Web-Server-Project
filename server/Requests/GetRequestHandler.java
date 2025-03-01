package server.Requests;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

import server.config.MimeTypes;

public class GetRequestHandler extends RequestHandler {

    public GetRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes) {
        super(file, outputStream, mimeTypes);
    }

    // @Override
    // public void handleRequest(Socket clientSocket) throws IOException {
    // try (OutputStream output = clientSocket.getOutputStream()) {
    // if (!file.exists()) {
    // sendErrorResponse(output, 404, "Not Found");
    // return;
    // }

    // if (file.isDirectory()) {
    // sendErrorResponse(output, 403, "Forbidden");
    // return;
    // }

    // sendFileResponse(output, file);
    // }
    // }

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
