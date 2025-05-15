package info.kgeorgiy.ja.barsukova.hello;

import info.kgeorgiy.java.advanced.hello.HelloServer;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Semaphore;


import static java.lang.Integer.parseInt;
import static java.lang.Math.max;

public class HelloUDPServer implements HelloServer {
    private ForkJoinPool receivers, workers;
    private DatagramSocket socket;


    public static void main(String[] args) {
        if (args == null || args.length != 2) {
            System.err.println("Usage:java HelloUDPServer <port> <threads>");
            return;
        }
        HelloUDPServer server = new HelloUDPServer();
        server.start(parseInt(args[0]), parseInt(args[1]));

    }

    @Override
    public void start(int port, int threads) {
        try {
            Semaphore semaphore = new Semaphore(10);
            socket = new DatagramSocket(port);
            receivers = new ForkJoinPool(max(threads / 2, 1));
            workers = new ForkJoinPool(max(threads - threads / 2, 1));
            for (int i = 0; i < max(threads / 2, 1); i++) {
                receivers.submit(() -> {
                    try {
                        while (!Thread.interrupted()) {
                            try {
                                semaphore.acquire();
                                byte[] buf_request = new byte[socket.getReceiveBufferSize()];
                                DatagramPacket request = new DatagramPacket(buf_request, buf_request.length);
                                try {
                                    socket.receive(request);
                                    workers.submit(() -> {
                                        try {
                                            String requestMessage = new String(request.getData(), request.getOffset()
                                                    , request.getLength(), StandardCharsets.UTF_8);
                                            String responseMessage = String.format("Hello, " + requestMessage);
                                            request.setData(responseMessage.getBytes(StandardCharsets.UTF_8));
                                            socket.send(request);
                                        } catch (IOException e) {
                                            System.out.println(e.getMessage());
                                        } finally {
                                            semaphore.release();
                                        }
                                    });
                                } catch (IOException e) {
                                    System.out.println(e.getMessage());
                                }
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }
                    } catch (SocketException e) {
                        System.out.println(e.getMessage());
                    }
                });
            }
        } catch (SocketException e) {
            System.out.println(e.getMessage());
        }
    }


    @Override
    public void close() {
        socket.close();
        // NOTE:
        // метод close не дожидается окончания потоков.
        // https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ExecutorService.html - тут туторил как правильно шатдаунить
        // в новых java есть shutdownNow()
        receivers.close();
        workers.close();
    }
}