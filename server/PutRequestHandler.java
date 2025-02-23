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
                 OutputStream outputStream = clientSocket.getOutputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {

                System.out.println("About to read from header");

                int contentLength = 0;

                String line;
                while ((line = reader.readLine()) != null && !line.isEmpty()) {
                    System.out.println("Header: " + line);
                    if (line.startsWith("Content-Length:")) {
                        contentLength = Integer.parseInt(line.substring(15).trim());
                    }
                }
                System.out.println("Manual Content-Length: " + contentLength);

                FileOutputStream fileOutputStream = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                int bytesRead;
                int totalBytesRead = 0;

                while(totalBytesRead < contentLength && (bytesRead = inputStream.read(buffer)) != -1){
                    fileOutputStream.write(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;
                }
                fileOutputStream.close();

                System.out.println("Total bytes read: " + totalBytesRead);

                String responseHeader = "HTTP/1.1 201 Created\r\n" +
                        "Content-Type: "
                        + mimeTypes.getMimeTypeFromExtension(file.getName().substring(file.getName().lastIndexOf('.') + 1))
                        + "\r\n" +
                        "Content-Length: " + file.length() + "\r\n" +
                        "\r\n";
                outputStream.write(responseHeader.getBytes());
                outputStream.flush();
                clientSocket.close();
            } catch (IOException e) {
                System.out.println("Error during PUT 2nd try handling: " + e.getMessage());
                sendErrorResponse(outputStream, 500, "Server Error");
            }
        } catch (IOException e) {
            System.out.println("Error during PUT 1st try handling: " + e.getMessage());
        }
    }
}
