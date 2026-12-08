package CentralServer;


// IMPORT PACKAGES =========================================================== //
import CentralServer.Objects.SocketObjectResponse;
import CentralServer.HTTP.HttpResponse;

import java.nio.charset.StandardCharsets;
import java.io.OutputStream;
import java.io.IOException;
import java.net.Socket;

public class RespondingServer implements Runnable {

    private final ManagementServer managementServer;

    private volatile boolean running = true;
    private volatile boolean queueStatus = true;

    public void end() {

        running = false;
    }

    public RespondingServer(ManagementServer managementServer) {

        this.managementServer = managementServer;
    }

    @Override
    public void run() {

        while (running || queueStatus) {

            if (!running && managementServer.isEmpty()) {

                queueStatus = false;
                continue;
            }

            Socket socket = null;

            try {

                SocketObjectResponse socketObject = managementServer.take();

                socket = socketObject.getSocket();

                HttpResponse response = socketObject.getResponse();

                // Convert response body into UTF-8 bytes.
                // =====================> byte[] responseBody = response.getBytes(StandardCharsets.UTF_8);

                // Construct HTTP response headers.
                String headers =
                    "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    // =====================> "Content-Length: " + responseBody.length + "\r\n" +
                    "Connection: close\r\n" +
                    "\r\n";

                OutputStream output = socket.getOutputStream();

                // Send HTTP headers.
                output.write(headers.getBytes(StandardCharsets.UTF_8));

                // Send HTTP response body.
                // =====================> output.write(responseBody);

                // Flush buffered output.
                output.flush(); 

            } catch (InterruptedException e) {

                // Intentional shutdown wake-up.
                // Continue to the shutdown condition.

            } catch (IOException e) {

                System.err.println(
                    "RespondingServer I/O error: " + e.getMessage()
                );

            } finally {

                // RespondingServer owns the socket at this stage.
                if (socket != null) {

                    try {
                        socket.close();
                    } catch (IOException e) {

                        System.err.println(
                            "Failed to close socket: " + e.getMessage()
                        );
                    }
                }
            }
        }

        System.out.println("RespondingServer Terminated");
    }
}
