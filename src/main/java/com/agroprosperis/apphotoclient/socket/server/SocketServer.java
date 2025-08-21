package com.agroprosperis.apphotoclient.socket.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketServer {
    private final int port;
    private final ExecutorService threadPool;
    private final Map<String, Socket> deviceSockets = new ConcurrentHashMap<>();

    private static final int SENSOR_PORT = 7007;
    private static final int POOL_SIZE = 10;

    public SocketServer(int port, int poolSize) {
        this.port = port;
        this.threadPool = Executors.newFixedThreadPool(poolSize);
    }

    public SocketServer() {
        this(SENSOR_PORT, POOL_SIZE);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is listening on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New connection from " + clientSocket.getInetAddress().getHostAddress());

                threadPool.submit(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            shutdownThreadPool();
        }
    }

    private void shutdownThreadPool() {
        if (threadPool != null && !threadPool.isShutdown()) {
            threadPool.shutdown();
            System.out.println("Thread pool shutdown initiated.");
        }
    }

    public void sendCommand(String deviceId, String command) {
        Socket socket = deviceSockets.get(deviceId);
        if (socket != null && socket.isConnected() && !socket.isClosed()) {
            try {
                OutputStream out = socket.getOutputStream();

                // Формуємо повідомлення
                String framedCommand = "$" + command + "$";
                byte[] data = new byte[framedCommand.length() + 4];
                data[0] = 0x0A; // LF
                data[1] = 0x0D; // CR
                System.arraycopy(framedCommand.getBytes(), 0, data, 2, framedCommand.length());
                data[data.length - 2] = 0x0A; // LF
                data[data.length - 1] = 0x0D; // CR

                out.write(data);
                out.flush();

                System.out.println("Відправлено команду \"" + command + "\" до датчика " + deviceId);

            } catch (IOException e) {
                System.err.println("Не вдалося надіслати команду: " + e.getMessage());
            }
        } else {
            System.err.println("Датчик " + deviceId + " не підключений.");
        }
    }

}

//Gprs:7007$08722b26e929.ngrok-free.app$internet$$$
