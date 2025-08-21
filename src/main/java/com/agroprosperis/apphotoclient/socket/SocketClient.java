package com.agroprosperis.apphotoclient.socket;

import org.apache.commons.io.IOUtils;

import java.io.*;
import java.net.Socket;

public class SocketClient {

    private static final int PORT = 7777;

    public byte[] getPhoto(String ip, int camNumber, int attempts){
        try {
            Socket clientSocket = new Socket (ip, PORT);
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
            bw.write(ip + "/" + camNumber + "/" + attempts + "<EOM>");
            bw.flush();

            //читаємо
            InputStream is = clientSocket.getInputStream();
            byte[] res = IOUtils.toByteArray(is);
            return res;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
