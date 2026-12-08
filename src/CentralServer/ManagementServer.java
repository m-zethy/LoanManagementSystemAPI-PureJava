package CentralServer;


// IMPORT PACKAGES =========================================================== //
import CentralServer.Objects.SocketObjectRequest;
import CentralServer.Objects.SocketObjectResponse;
import CentralServer.HTTP.*;
import CustomExceptions.HttpParseException;


// IMPORT JAVA LIBRARY ======================================================= //
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.io.IOException;
import java.net.Socket;


// MAIN CLASS ================================================================ //
public class ManagementServer implements Runnable {
    
    // INITIALIZATION VARIABLES  ============================================== //
    private final BlockingQueue<SocketObjectResponse> mainQueue;
    private final ReceivingServer receivingServer;
    private final HttpParser httpParser;
    
    
    // TERMINATION VARIABLES ================================================= //
    private volatile boolean running = true;
    private volatile boolean queueStatus = true;
    
    
    // TERMINATION METHOD ==================================================== //
    public void end() {
        running = false;
    }
    
    
    // CONSTRUCTOR =========================================================== //
    public ManagementServer(ReceivingServer receivingServer) {

        this.receivingServer = receivingServer;
        mainQueue = new LinkedBlockingQueue<>(100);
        httpParser = new HttpParser();
    }
    
    
    // RUNNABLE METHOD ======================================================= //
    @Override
    public void run() {
        
        // Continuous execution until ended
        while (running || queueStatus) {
            
            // Argument for draining before terminating
            if (!running && receivingServer.isEmpty()) {

                queueStatus = false;
                continue;
            }
            
            // Socket declaration and status
            SocketObjectRequest socketObject = null;
            Socket socket = null;
            HttpRequest httpRequest = null;
            boolean transferred = false;
            
            // Process execution
            try {
                
                // Dequeue from the queue
                socketObject = receivingServer.take();
                
                socket = socketObject.getSocket();
                httpRequest = socketObject.getResponse();
                
                socket.setSoTimeout(5000);
                
                // Process completion and queueing 
                HttpResponse httpResponse = null;

                SocketObjectResponse newSocketObject = new SocketObjectResponse(socket, httpResponse);

                boolean accepted = mainQueue.offer(newSocketObject);
                
                // Argument for successful queueing
                if (accepted) {

                    transferred = true;
                } else {

                    // NEEDED IMPLEMENTATION: USING HTTP RESPONSE ERROR
                }

            } catch (InterruptedException e) {

                // Intentional shutdown wake-up.
                // Continue to the shutdown condition.
            } catch (IOException e) {

                System.err.println("ManagementServer I/O error: " + e.getMessage());
            } finally {
                
                // Closing socket for unusuccessful execution process
                if (socket != null && !transferred) {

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
        
        // Termination message
        System.out.println("ManagementServer Terminated");
    }
    
    
    // INSTANCIATED METHODS ================================================== //
    public SocketObjectResponse take() throws InterruptedException {

        return mainQueue.take();
    }

    public boolean isEmpty() {

        return mainQueue.isEmpty();
    }
}
