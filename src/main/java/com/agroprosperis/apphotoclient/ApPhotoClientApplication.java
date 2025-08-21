package com.agroprosperis.apphotoclient;

import com.agroprosperis.apphotoclient.socket.server.SocketServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApPhotoClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApPhotoClientApplication.class, args);
        new SocketServer().start();
    }

}
