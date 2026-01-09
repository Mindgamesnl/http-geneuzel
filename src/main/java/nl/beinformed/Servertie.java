package nl.beinformed;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Spliterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servertie implements Closeable {

    private final ExecutorService requestHandlerPool = Executors.newVirtualThreadPerTaskExecutor();
    private ServerSocket serverSocket;
    private final Thread acceptThread;

    public Servertie(int port) throws IOException {
        serverSocket = new ServerSocket(port);

        Thread.Builder builder = Thread.ofVirtual().name("Server-Accept-" + port);
        Runnable serverTask = () -> {
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    requestHandlerPool.execute(() -> {
                        try {
                            onClient(clientSocket);
                        } catch (Throwable e) {
                            try {
                                clientSocket.close();
                            } catch (IOException ex) {
                                throw new RuntimeException(ex);
                            }
                            e.printStackTrace();
                        }
                    });
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                }
            }
        };
        acceptThread = builder.start(serverTask);
    }

    private void onClient(Socket clientSocket) throws Throwable {
        try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            // server -> client
            try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
                // client -> server (what we receive)

                System.out.println("Start met request");

                StringBuilder headersSb = new StringBuilder();
                String httpBang = null;
                int nrOfLines = 0;

                boolean firstLine = true;
                for (String line = ""; line != null; line = TimeoutUtil.getResultOrDie(10, in::readLine, String.class)) {
                    if (line.isEmpty() && !firstLine) {
                        break;
                    } else if (firstLine) {
                        firstLine = false;
                        continue;
                    } else if (httpBang == null) {
                        httpBang = line;
                        nrOfLines++;
                        continue;
                    }

                    nrOfLines++;
                    headersSb.append(line).append(System.lineSeparator());
                }

                System.out.println("Number of lines " + nrOfLines);
                System.out.println("bang: " + httpBang);
                System.out.println("Headers: " + headersSb.toString());

                //Parse headers
                Headers headers = Headers.create(headersSb.toString().split(System.lineSeparator()));

                if (headers.hasHeader("Content-Length")) {
                    
                }
            }
        }
    }

    @Override
    public void close() throws IOException {
        serverSocket.close();
        requestHandlerPool.close();
        try {
            acceptThread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
