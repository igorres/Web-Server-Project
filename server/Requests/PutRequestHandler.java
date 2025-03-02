package server.Requests;

import java.io.*;
import java.net.Socket;
import server.config.MimeTypes;

public class PutRequestHandler extends RequestHandler {

    int contentLength;
    BufferedReader reader;

    // Initialize the handler with the given file, output stream, MIME types,
    // content length, and reader
    public PutRequestHandler(File file, OutputStream outputStream, MimeTypes mimeTypes, int contentLength,
            BufferedReader reader) {
        super(file, outputStream, mimeTypes);
        this.contentLength = contentLength;
        this.reader = reader;
    }

    // Handle the PUT request
    @Override
    public void handleRequest(Socket clientSocket) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file, false)) {
            // Read the expected number of characters from the BufferedReader.
            char[] bodyChars = new char[contentLength];
            int totalRead = 0;
            while (totalRead < contentLength) {
                int read = reader.read(bodyChars, totalRead, contentLength - totalRead);
                if (read == -1)
                    break;
                totalRead += read;
            }

            // Convert the characters to bytes.
            // Make sure the encoding matches what the client used.
            byte[] bodyBytes = new String(bodyChars, 0, totalRead).getBytes("ISO-8859-1");

            // Write the bytes using FileOutputStream.
            fos.write(bodyBytes);
            sendSuccessfulResponse(201, "Created");
        } catch (IOException e) {
            sendErrorResponse(outputStream, 500, "Server Error");
        }
    }

}
