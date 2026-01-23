package nl.beinformed;

import nl.beinformed.body.BodyReadingContext;
import nl.beinformed.router.RequestHandler;
import nl.beinformed.router.Router;

import java.io.*;
import java.lang.reflect.Type;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servertie implements Closeable {

    private final Router router = new Router();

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

                if (!headers.hasHeader("Content-Length")) {
                    System.out.println("No Content-Length present, returning.");
                    //Return 400 with out PrintWriter
                    return;
                }

                int bodyBytes = Integer.parseInt(headers.getHeader("Content-Length"));

                //Pop empty second line between header and body
                in.readLine();
                StringBuilder bodyReader = new StringBuilder();
                String line;
                while ( (line = in.readLine()) != null && bodyReader.length() < bodyBytes) {
                    bodyReader.append(line);
                }
                String body = bodyReader.toString();

                if (!headers.hasHeader("Content-Type")) {
                    System.out.println("No Content-Type present, returning");
                    //Return 400 with out PrintWriter
                    return;
                }
                String contentType = headers.getHeader("Content-Type");

                BodyReadingContext bodyProcessor = new BodyReadingContext(contentType);
                bodyProcessor.readBody(body, out);

                router.handle();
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

    public void get(String path, RequestHandler handler) {
        router.on(path, handler);
    }
}
