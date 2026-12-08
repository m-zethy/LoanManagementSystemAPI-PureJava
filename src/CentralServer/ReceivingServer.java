package CentralServer;


// IMPORT PACKAGES =========================================================== //
import CustomExceptions.HttpParseException;
import CentralServer.HTTP.HttpRequest;
import CentralServer.Objects.SocketObjectRequest;


// IMPORT JAVA LIBRARY ======================================================= //
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;


// MAIN CLASS ================================================================ //
public class ReceivingServer implements Runnable {
    
    // INITIALIZATION VARIABLES ============================================== //
    private BlockingQueue<SocketObjectRequest> mainQueue;
    
    
    // SERVER LIFE VARIABLES ================================================= //
    private ServerSocket serverSocket;
    private volatile boolean running = true;
    
    
    // TERMINATION METHOD ==================================================== //
    public void end() throws IOException {
        
        running = false;
        
        if (serverSocket != null && !serverSocket.isClosed()) {
        
            serverSocket.close();
        }
    }
    
    
    // OCNSTRUCTOR =========================================================== //
    public ReceivingServer() throws IOException {
    
        mainQueue = new LinkedBlockingQueue<>(100) {};
        serverSocket = new ServerSocket(8080);
    }
    
    
    // RUNNABLE METHOD ======================================================= //
    @Override
    public void run() {
        
        // Continuous execution until ended
        while (running) {
            
            // Socket declaration and status
            Socket socket = null;
            boolean transferred = false;
            
            // Http request declaration
            HttpRequest httpRequest = null;
            
            // Process execution
            try {
                
                // Accepting request and establishing connection
                socket = serverSocket.accept();
                
                System.out.println("Connection Successful!");
                
                socket.setSoTimeout(5000);
                
                // Object variables declaration;
                String requestLine = null;
                String hostHeader = null;
                String contentTypeHeader = null;
                String contentLengthHeader = null;
                String acceptHeader = null;
                String connectHeader = null;
                String transferEncodingHeader = null;
                String contentEncodingHeader = null;
                
                // Reads the request line of the Http request
                requestLine = readHttpHeaderLine(socket.getInputStream());

                if (requestLine == null) {

                    System.err.println("Connection terminated without an HTTP request.");
                    continue;
                }
                
                // Validates the request line
                requestLineValidator(requestLine);
                System.out.println("HTTP Request Line: " + requestLine);
                
                // Reads every header involved
                String header;

                while ((header = readHttpHeaderLine(socket.getInputStream())) != null && !header.isEmpty()) {
                    
                    // Validates header line
                    headersValidator(header);
                    
                    if (header.contains("Host")) {
                    
                        hostHeader = header;
                    } else if (header.contains("Content-Type")) {
                    
                        contentTypeHeader = header;
                    } else if (header.contains("Content-Length")) {
                    
                        contentLengthHeader = header;
                    } else if (header.contains("Accept")) {
                    
                        acceptHeader = header;
                    } else if (header.contains("Connect")) {
                    
                        connectHeader = header;
                    } else if (header.contains("Transfer-Encoding")) {
                    
                        transferEncodingHeader = header;
                    } else if (header.contains("Content-Encoding")) {
                    
                        contentEncodingHeader = header;
                    } else {
                    
                        throw new HttpParseException("Unrecognized header name for a Header Line.");
                    }
                    
                    System.out.println("HTTP Header: " + header);
                }

                if (header == null) {

                    System.err.println("Client disconnected before completing HTTP headers.");
                    continue;
                }

                System.out.println("End of HTTP Headers.");
                System.out.println();
                
                // Creating an HttpRequest object
                httpRequest = new HttpRequest(
                        requestLine, 
                        hostHeader, 
                        contentTypeHeader, 
                        contentLengthHeader, 
                        acceptHeader, 
                        connectHeader, 
                        transferEncodingHeader, 
                        contentEncodingHeader
                );
                
                // Process completion and queueing 
                SocketObjectRequest socketObjectRequest = new SocketObjectRequest(socket, httpRequest);
                
                boolean accepted = mainQueue.offer(socketObjectRequest);

                // Argument for successful queueing
                if (accepted) {

                    transferred = true;
                } else {

                    // NEEDED IMPLEMENTATION: USING HTTP RESPONSE ERROR
                }
            }catch (HttpParseException e) {
                
                System.err.println("Http parsing error: " + e.getMessage());
            } catch (SocketTimeoutException e) {

                System.err.println("Client timed out.");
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
        System.out.println("ReceivingServer Terminated");
    }
    
    
    // INSTANCIATED METHODS ================================================== //
    public SocketObjectRequest take() throws InterruptedException {
    
        return mainQueue.take();
    }
    
    public boolean isEmpty() {
    
        return mainQueue.isEmpty();
    }
    
    
    // VALIDTOR METHODS ====================================================== //
    public void requestLineValidator(String requestLine) throws HttpParseException {
        
        String[] requestLineParts = requestLine.trim().split("\\s+");
        
        if (requestLineParts.length != 3) {
        
            throw new HttpParseException("Invalid request line structure.");
        }
        
        String method = requestLineParts[0].trim();
        String path = requestLineParts[1].trim();
        String httpVersion = requestLineParts[2].trim();
        
        if (!java.util.Set.of(
                "GET", 
                "POST", 
                "PUT", 
                "PATCH", 
                "DELETE"
        ).contains(method)) {
        
            throw new HttpParseException("Unrecognized Http method.");
        }
        
        if (path.contains("//")) {
        
            throw new HttpParseException("Invalid path resource structure.");
        }
        
        if (httpVersion.equals("HTTP/1.1")) {
        
            throw new HttpParseException("Unsupported Http version request.");
        }
    }
    
    public String headersValidator(String header) throws HttpParseException {
        
        if (header.contains("::")) {
        
            throw new HttpParseException("Invalid header structure.");
        }
        
        int colonIndex = header.indexOf(':');

        String headerName = header.substring(0, colonIndex).trim();
        
        if (!java.util.Set.of(
                "Host",
                "Content-Type",
                "Content-Length",
                "Accept",
                "Connect",
                "Transfer-Encoding",
                "Content-Encoding"
        ).contains(headerName)) {
        
            throw new HttpParseException("Unrecognized header name for a Header Line.");
        }
        
        return headerName;
    }
    
    
    // READER METHODS ======================================================== //
    public String readHttpHeaderLine(InputStream input) throws HttpParseException, IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        int currentByte;
        int previousByte = -1;

        while ((currentByte = input.read()) != -1) {

            if (previousByte == '\r' && currentByte == '\n') {

                byte[] lineBytes = buffer.toByteArray();

                // Remove the previously stored '\r'.
                return new String(
                    lineBytes,
                    0,
                    lineBytes.length - 1,
                    StandardCharsets.US_ASCII
                );
            }

            buffer.write(currentByte);
            previousByte = currentByte;
        }

        if (buffer.size() == 0) {
            return null;
        }

        throw new HttpParseException("Incomplete HTTP line: missing CRLF.");
    }
    
    public byte[] readHttpBody(InputStream input, int contentLength) throws HttpParseException, IOException {
    
        byte[] bodyByte = new byte[contentLength];
        
        int totalRead = 0;
        
        while (totalRead < contentLength) {
        
            int bytesRead = input.read(bodyByte, totalRead, contentLength - totalRead);
            
            if (bytesRead == -1) {
            
                throw new HttpParseException("Incomplete body sturcture.");
            }
            
            totalRead+=bytesRead;
        }
        
        return bodyByte;
    }
    
}
