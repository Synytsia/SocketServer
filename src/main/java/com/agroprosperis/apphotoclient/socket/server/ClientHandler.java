package com.agroprosperis.apphotoclient.socket.server;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

//    @Override
//    public void run() {
//        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
//            String message;
//            while ((message = in.readLine()) != null) {
//               System.out.println("[" + clientSocket.getInetAddress().getHostAddress() + "] Received: " + message);
//                // Місце для обробки даних або запису в БД
//            }
//
//        } catch (IOException e) {
//            System.err.println("Connection error with " + clientSocket.getInetAddress().getHostAddress() + ": " + e.getMessage());
//        } finally {
//            try {
//                clientSocket.close();
//                System.out.println("Connection closed with " + clientSocket.getInetAddress().getHostAddress());
//            } catch (IOException e) {
//                System.err.println("Error closing connection: " + e.getMessage());
//            }
//        }
//    }

    @Override
    public void run() {
        try (InputStream in = clientSocket.getInputStream()) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int b;
            boolean insideFrame = false;

            while ((b = in.read()) != -1) {
                // Шукаємо початок пакету (0x0A 0x0D $)
                if (!insideFrame) {
                    if (b == 0x0A) {           // LF
                        int next = in.read();
                        if (next == 0x0D) {    // CR
                            int start = in.read();
                            if (start == '$') {
                                buffer.reset();
                                insideFrame = true;
                            }
                        }
                    }
                } else {
                    // Усередині фрейму
                    if (b == '$') {
                        int lf = in.read();
                        int cr = in.read();
                        if (lf == 0x0A && cr == 0x0D) {
                            // Кінець пакету
                            String message = buffer.toString("UTF-8");
                            System.out.println("[" + clientSocket.getInetAddress().getHostAddress() + "] Received: " + message);

                            // тут можна викликати обробку, збереження в БД і т.п.

                            buffer.reset();
                            insideFrame = false;
                        } else {
                            // Це був не кінець, додаємо все назад у буфер
                            buffer.write('$');
                            if (lf != -1) buffer.write(lf);
                            if (cr != -1) buffer.write(cr);
                        }
                    } else {
                        buffer.write(b);
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Connection error with " + clientSocket.getInetAddress().getHostAddress() + ": " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                System.out.println("Connection closed with " + clientSocket.getInetAddress().getHostAddress());
            } catch (IOException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}

