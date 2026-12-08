package CentralServer.Objects;


// IMPORT PACKAGES =========================================================== //
import CentralServer.HTTP.HttpResponse;


// IMPORT JAVA LIBRARY ======================================================= //
import java.net.Socket;

public class SocketObjectResponse {
    
    private final Socket socket;
    private final HttpResponse httpResponse;
    
    public SocketObjectResponse (Socket socket, HttpResponse httpRequest) {
    
        this.socket = socket;
        this.httpResponse = httpRequest;
    }
    
    public Socket getSocket() {
    
        return socket;
    }
    
    public HttpResponse getResponse() {
    
        return httpResponse;
    }
    
}

