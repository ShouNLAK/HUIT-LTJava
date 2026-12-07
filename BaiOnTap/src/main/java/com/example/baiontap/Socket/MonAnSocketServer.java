package com.example.baiontap.Socket;

import com.example.baiontap.Model.MonAn;
import com.example.baiontap.Service.MonAnService;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

@Component
public class MonAnSocketServer implements CommandLineRunner {
    private final MonAnService monAnService;
    private ServerSocket serverSocket;

    public MonAnSocketServer(MonAnService monAnService) {
        this.monAnService = monAnService;
    }

    @Override
    public void run(String... args) {
        Thread serverThread = new Thread(new Runnable() {
            @Override
            public void run() {
                batDauServer();
            }
        });
        serverThread.setName("socket-server-6060");
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private void batDauServer() {
        try {
            serverSocket = new ServerSocket(6060);
            System.out.println("Socket server dang lang nghe tai cong 6060...");
            while (!serverSocket.isClosed()) {
                Socket client = serverSocket.accept();
                Thread clientThread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        xuLyClient(client);
                    }
                });
                clientThread.setDaemon(true);
                clientThread.start();
            }
        } catch (IOException e) {
            if (serverSocket != null && !serverSocket.isClosed()) {
                System.out.println("Loi Socket server: " + e.getMessage());
            }
        }
    }

    private void xuLyClient(Socket client) {
        try (Socket socket = client;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String dong = in.readLine();
            if (dong == null) {
                return;
            }
            String phanHoi = traCuuMonAn(dong.trim());
            out.println(phanHoi);
        } catch (IOException e) {
            System.out.println("Loi xu ly client: " + e.getMessage());
        }
    }

    private String traCuuMonAn(String maChuoi) {
        try {
            int maMon = Integer.parseInt(maChuoi);
            MonAn monAn = monAnService.timTheoMa(maMon);
            if (monAn == null) {
                return "KHONG_TIM_THAY";
            }
            return monAn.getTenMon() + " - con " + monAn.getSoPhanConLai() + " phan";
        } catch (NumberFormatException e) {
            return "KHONG_TIM_THAY";
        }
    }

    @PreDestroy
    public void dungServer() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Loi dong Socket server: " + e.getMessage());
        }
    }
}
