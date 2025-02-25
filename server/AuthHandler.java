package server;

import java.io.*;
import java.util.Base64;
import java.net.Socket;

public class AuthHandler {

    public boolean authenticate(Socket clientSocket, File requestedFile, String authHeader) throws IOException {
        File passwordFile = new File(requestedFile.getParent(), ".passwords");

        if (passwordFile.exists()) {
            System.out.println("Password file exists");
            if(authHeader == null) {
                unauthorized(clientSocket);
                return false;
            }

            String[] userInfo = decode(authHeader);
            if(!validate(passwordFile, userInfo[0], userInfo[1])){
                forbidden(clientSocket);
                return false;
            }
        }
        return true; //True if username and password check out, or requested file does not have .password file
    }

    private void unauthorized(Socket clientSocket) throws IOException {
        OutputStream outputStream = clientSocket.getOutputStream();
        String response = "HTTP/1.1 401 Unauthorized\r\n+" +
                "WWW-Authenticate: Basic realm= 667 Server \r\n" +
                "Content-Length: \r\n" +
                "\r\n";
        outputStream.write(response.getBytes());
    }

    private void forbidden(Socket clientSocket) throws IOException {
        OutputStream outputStream = clientSocket.getOutputStream();
        String response = "HTTP/1.1 403 Forbidden\r\n+" +
                "WWW-Authenticate: Basic realm= 667 Server \r\n" +
                "Content-Length: \r\n" +
                "\r\n";
        outputStream.write(response.getBytes());
    }

    private String[] decode(String authHeader) {
        if(authHeader.startsWith("Basic ")) {
            String base64UserInfo = authHeader.substring(6);
            String decoded = new String(Base64.getDecoder().decode(base64UserInfo));
            String[] userInfo = decoded.split(":", 2);
            if(userInfo.length == 2) {
                return userInfo;
            } else {
                return null;
            }
        }
        return null;
    }

    private boolean validate(File passwordFile, String username, String password) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(passwordFile))) {
            String line;
            while((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if(parts.length == 2 && parts[0].equals(username) && parts[1].equals(password)) {
                    return true;
                }
            }
        }
        return false;
    }

}
