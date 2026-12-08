package CentralServer.Objects;


// IMPORT PACKAGES =========================================================== //
import CentralServer.HTTP.HttpRequest;


// IMPORT JAVA LIBRARY ======================================================= //
import java.net.Socket;

public class SocketObjectRequest {
    
    private final Socket socket;
    private final HttpRequest httpRequest;
    
    public SocketObjectRequest (Socket socket, HttpRequest httpRequest) {
    
        this.socket = socket;
        this.httpRequest = httpRequest;
    }
    
    public Socket getSocket() {
    
        return socket;
    }
    
    public HttpRequest getResponse() {
    
        return httpRequest;
    }
    
}

