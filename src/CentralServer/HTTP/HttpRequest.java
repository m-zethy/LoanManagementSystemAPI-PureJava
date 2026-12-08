package CentralServer.HTTP;


// MAIN CLASS
public class HttpRequest {
    
    // OBJECT VARIABLES ====================================================== //
    private String requestLine;
    private String hostHeader;
    private String contentTypeHeader;
    private String contentLengthHeader;
    private String acceptHeader;
    private String connectHeader;
    private String transferEncodingHeader;
    private String contentEncodingHeader;
    
    
    // CONSTRUCTOR =========================================================== //
    public HttpRequest(
            String requestLine,
            String hostHeader,
            String contentTypeHeader,
            String contentLengthHeader,
            String acceptHeader,
            String connectHeader,
            String transferEncodingHeader,
            String contentEncodingHeader
    ) {
    
        this.requestLine = requestLine;
        this.hostHeader = hostHeader;
        this.contentTypeHeader = contentTypeHeader;
        this.contentLengthHeader = contentLengthHeader;
        this.acceptHeader = acceptHeader;
        this.connectHeader = connectHeader;
        this.transferEncodingHeader = transferEncodingHeader;
        this.contentEncodingHeader = contentEncodingHeader;
    }
    
    
    // GETTER METHODS ======================================================== //
    public String getRequestLine() {

        return requestLine;
    }
    
    public String getHostHeader() {

        return hostHeader;
    }
    
    public String getContentTypeHeader() {

        return contentTypeHeader;
    }
    
    public String getContentLengthHeader() {

        return contentLengthHeader;
    }
    
    public String getAcceptHeader() {

        return acceptHeader;
    }
    
    public String getConnectHeader() {

        return connectHeader;
    }
    
    public String getTransferEncodingHeader() {

        return transferEncodingHeader;
    }
    
    public String getContentEncodingHeader() {

        return contentEncodingHeader;
    }
    
    public String getRequestLineMethod() {
    
        String requestLine = getRequestLine();   
        String[] requestLineParts = requestLine.trim().split("\\s+");
        
        return requestLineParts[0].trim();
    }
    
    public String getRequestLinePathResource() {
    
        String requestLine = getRequestLine();   
        String[] requestLineParts = requestLine.trim().split("\\s+");
        
        return requestLineParts[1].trim();
    }
    
    public String getRequestLineHttpVersion() {
    
        String requestLine = getRequestLine();   
        String[] requestLineParts = requestLine.trim().split("\\s+");
        
        return requestLineParts[2].trim();
    }
    
}
