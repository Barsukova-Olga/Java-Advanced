package info.kgeorgiy.ja.barsukova.hello;

import info.kgeorgiy.java.advanced.hello.NewHelloClient;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

import static java.lang.Integer.parseInt;

public class HelloUDPClient implements NewHelloClient {
    private List<Request> requests;

    public static void main(String[] args) {
        if (args == null || args.length != 5) {
            System.err.println("Usage: java HelloUDPClient <host> <port> <prefix> <threads> <requests>");
            return;
        }
        NewHelloClient client = new HelloUDPClient();
        client.run(args[0], parseInt(args[1]), args[2], parseInt(args[3]), parseInt(args[4]));
    }

    @Override
    public void run(String host, int port, String prefix, int requests, int threads) {
        this.requests = genRequests(host, port, prefix, requests);
        runInThreadPool(threads);
    }

    @Override
    public void newRun(List<Request> requests, int threads) {
        this.requests = requests;
        runInThreadPool(threads);
    }

    private List<Request> genRequests(String host, int port, String prefix, int requests) {
        List<Request> list_requests = new ArrayList<>();
        for (int requestId = 1; requestId <= requests; requestId++) {
            list_requests.add(new Request(host, port, String.format("%s%d_$", prefix, requestId)));
        }
        return list_requests;
    }


    private void runInThreadPool(int threads) {
        try (ForkJoinPool workers = new ForkJoinPool(threads)) {
            IntStream.range(1, threads + 1).forEach(threadId ->
                    workers.execute(() -> {
                        try (DatagramSocket socket = new DatagramSocket()) {
                            socket.setSoTimeout(500);
                            for (Request requestInfo : requests) {
                                String requestMessage = requestInfo.template().replaceAll("\\$",
                                        String.valueOf(threadId));
                                System.out.printf("Request: " + requestMessage);
                                byte[] buf_request = requestMessage.getBytes(StandardCharsets.UTF_8);
                                InetAddress address;
                                try {
                                    address = InetAddress.getByName(requestInfo.host());
                                } catch (UnknownHostException e) {
                                    throw new RuntimeException(e);
                                }
                                DatagramPacket request = new DatagramPacket(buf_request, buf_request.length, address,
                                        requestInfo.port());
                                while (!Thread.interrupted()) {
                                    try {
                                        socket.send(request);
                                        byte[] buf_response = new byte[socket.getReceiveBufferSize()];
                                        DatagramPacket response = new DatagramPacket(buf_response, buf_response.length);
                                        socket.receive(response);
                                        String responseMessage = new String(response.getData(), response.getOffset(),
                                                response.getLength(), StandardCharsets.UTF_8);
                                        if (responseMessage.endsWith(requestMessage)) {
                                            System.out.printf("Response: " + responseMessage);
                                            break;
                                        }
                                    } catch (IOException e) {
                                        System.out.println(e.getMessage());
                                    }
                                }
                            }
                        } catch (SocketException e) {
                            System.err.println("Error connection: " + e.getMessage());
                        }
                    })
            );
        }
    }
}