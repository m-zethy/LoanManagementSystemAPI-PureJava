package CentralServer.HTTP;


// IMPORT PACKAGES =========================================================== //
import CustomExceptions.HttpParseException;
import CentralServer.DomainClasses.*;
import CentralServer.ManagementClasses.*;


// IMPORT JAVA LIBRARY ======================================================= //
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;


// MAIN CLASS
public class HttpResponse {
    
    // OBJECT VARIABLES ====================================================== //
    private String statusLine = null;
    private String hostHeader = null;
    private String contentTypeHeader = null;
    private String contentLengthHeader = null;
    private String acceptHeader = null;
    private String connectHeader = null;
    private String transferEncodingHeader = null;
    private String contentEncodingHeader = null;
    private String responseBody = null;
    
    
    // MANAGEMENT VARIABLES ================================================== //
    private final BorrowerAccountManagement borrowerAccountManagement;
    private final LoanAccountManagement loanAccountManagement;
    private final PaymentAccountManagement paymentAccountManagement;
    
    
    // CONSTRUCTOR =========================================================== //
    public HttpResponse(
            String httpVersion,
            String statusCode,
            String reasonPhrase,
            String hostHeader,
            String contentTypeHeader,
            String contentLengthHeader,
            String acceptHeader,
            String connectHeader,
            String transferEncodingHeader,
            String contentEncodingHeader,
            String responseBody
    ) {
        
        borrowerAccountManagement = new BorrowerAccountManagement();
        loanAccountManagement = new LoanAccountManagement();
        paymentAccountManagement = new PaymentAccountManagement();
        
        setStatusLine(httpVersion, statusCode, reasonPhrase);
        setHostHeader(hostHeader);
        setContentTypeHeader(contentTypeHeader);
        setContentLengthHeader(contentLengthHeader);
        setAcceptHeader(acceptHeader);
        setConnectHeader(connectHeader);
        setTransferEncodingHeader(transferEncodingHeader);
        setContentEncodingHeader(contentEncodingHeader);
        setResponseBody(responseBody);
    }
    
    
    // SETTER METHODS ======================================================== //
    public void setStatusLine(String httpVersion, String statusCode, String reasonPhrase) {
        
        if (httpVersion != null && statusCode != null && reasonPhrase != null) {
        
            this.statusLine = httpVersion + " " + statusCode + " " + reasonPhrase;
        }
    }
    
    public void setHostHeader(String hostHeader) {

        if (hostHeader != null) {
        
            this.hostHeader = "Host: " + hostHeader;
        }
    }
    
    public void setContentTypeHeader(String contentTypeHeader) {

        if (contentTypeHeader != null) {
        
            this.contentTypeHeader = "Content-Type: " + contentTypeHeader;
        }
    }
    
    public void setContentLengthHeader(String contentLengthHeader) {

        if (contentLengthHeader != null) {
        
            this.contentLengthHeader = "Content-Length: " + contentLengthHeader;
        }
    }
    
    public void setAcceptHeader(String acceptHeader) {

        if (acceptHeader != null) {
        
            this.acceptHeader = "Accept: " + acceptHeader;
        }
    }
    
    public void setConnectHeader(String connectHeader) {

        if (connectHeader != null) {
        
            this.connectHeader = "Connect: " + connectHeader;
        }
    }
    
    public void setTransferEncodingHeader(String transferEncodingHeader) {

        if (transferEncodingHeader != null) {
        
            this.transferEncodingHeader = "Transfer-Encoding: " + transferEncodingHeader;
        }
    }
    
    public void setContentEncodingHeader(String contentEncodingHeader) {

        if (contentEncodingHeader != null) {
        
            this.contentEncodingHeader = "Content-Encoding: " + contentEncodingHeader;
        }
    }
    
    public void setResponseBody (String responseBody) {
    
        if (responseBody != null) {
        
            this.responseBody = responseBody;
        }
    }
    
    
    // CREATE METHODS ======================================================== //
    public String createHttpHeaderResponse() {
    
        String httpResponse = null;
        
        if (statusLine != null) {
        
            httpResponse = httpResponse + statusLine + "\r\n";
            
            if (hostHeader != null) {
            
                httpResponse = httpResponse + hostHeader + "\r\n";
            }
            
            if (contentTypeHeader != null) {
            
                httpResponse = httpResponse + contentTypeHeader + "\r\n";
            }
            
            if (contentLengthHeader != null) {
            
                httpResponse = httpResponse + contentLengthHeader + "\r\n";
            }
            
            if (acceptHeader != null) {
            
                httpResponse = httpResponse + acceptHeader + "\r\n";
            }
            
            if (connectHeader != null) {
            
                httpResponse = httpResponse + connectHeader + "\r\n";
            }
            
            if (transferEncodingHeader != null) {
            
                httpResponse = httpResponse + transferEncodingHeader + "\r\n";
            }
            
            if (contentEncodingHeader != null) {
            
                httpResponse = httpResponse + contentEncodingHeader + "\r\n";
            }
            
            httpResponse = httpResponse + "\r\n";
            
            if (responseBody != null) {
            
                httpResponse = httpResponse + responseBody;
            }
            
            return httpResponse;
        } else {
        
            return null;
        }
    }
    
    public String createHttpBodyJSONPlainResponse (String[] JSONProperties, String[] JSONValues, int[] JSONValuesFormat) throws IllegalArgumentException {
        
        if (!(JSONProperties.length == JSONValues.length && JSONValues.length == JSONValuesFormat.length)) {
        
            throw new IllegalArgumentException("Incomplete parameter argument.");
        }
        
        String responseBody = null;
        
        responseBody = responseBody + "{\n";
        
        for (int i = 0; i < JSONProperties.length; i++) {
            
            String bodyLine = null;
            
            switch (JSONValuesFormat[i]) {
            
                case 1:
                    bodyLine = "\"" + JSONProperties[i] + "\": " + JSONValues[i];
                    break;
                    
                case 2:
                    bodyLine = "\"" + JSONProperties[i] + "\": \"" + JSONValues[i] + "\"";
                    break;
                    
                default:
                    throw new IllegalArgumentException("Invalid values format.");
            }
            
            if (i != JSONProperties.length - 1) {
            
                responseBody = bodyLine + ",\n";
            } else {
            
                responseBody = bodyLine + "\n";
            }
        }
        
        responseBody = responseBody + "}";
        
        return responseBody;
    }
    
    public String createHttpBodyJSONAccountResponse(int accountType, int accountID, int[] accountProperties) throws SQLException, IllegalArgumentException {
        
        String responseBody = null;
        
        responseBody = responseBody + "{\n";
        
        switch (accountType) {
            
            case 1: // Borrower account type
                responseBody = responseBody + createJSONBorrowerAccount(accountID, accountProperties);
                break;
                
            case 2: // Loan account type
                responseBody = responseBody + createJSONLoanAccount(accountID, accountProperties);
                break;
                
            case 3: // Payment account type
                responseBody = responseBody + createJSONPaymentAccount(accountID, accountProperties);
                
            default:
                throw new IllegalArgumentException("Unrecognized account type.");
        }
        
        responseBody = responseBody + "}";
        
        return responseBody;
    }
    
    private String createJSONBorrowerAccount(int borrowerID, int[] borrowerProperties) throws SQLException {
    
        String JSONBodyDetails = null;
        
        for (int i = 0; i < borrowerProperties.length; i++) {
        
            if (i != borrowerProperties.length - 1) {
            
                JSONBodyDetails = JSONBodyDetails + borrowerAccountManagement.getObjectProperty(borrowerID, borrowerProperties[i]) + ",\n";
            } else {
            
                JSONBodyDetails = JSONBodyDetails + borrowerAccountManagement.getObjectProperty(borrowerID, borrowerProperties[i]) + "\n";
            }
        }
        
        return JSONBodyDetails;
    }
    
    private String createJSONLoanAccount(int loanAccountID, int[] loanAccountProperties) throws SQLException {
    
        String JSONBodyDetails = null;
        
        for (int i = 0; i < loanAccountProperties.length; i++) {
        
            if (i != loanAccountProperties.length - 1) {
            
                JSONBodyDetails = JSONBodyDetails + loanAccountManagement.getObjectProperty(loanAccountID, loanAccountProperties[i]) + ",\n";
            } else {
            
                JSONBodyDetails = JSONBodyDetails + loanAccountManagement.getObjectProperty(loanAccountID, loanAccountProperties[i]) + "\n";
            }
        }
        
        return JSONBodyDetails;
    }
    
    private String createJSONPaymentAccount(int paymentID, int[] paymentProperties) throws SQLException {
    
        String JSONBodyDetails = null;
        
        for (int i = 0; i < paymentProperties.length; i++) {
        
            if (i != paymentProperties.length - 1) {
            
                JSONBodyDetails = JSONBodyDetails + paymentAccountManagement.getObjectProperty(paymentID, paymentProperties[i]) + ",\n";
            } else {
            
                JSONBodyDetails = JSONBodyDetails + paymentAccountManagement.getObjectProperty(paymentID, paymentProperties[i]) + "\n";
            }
        }
        
        return JSONBodyDetails;
    }
    
    public String createHttpBodyTextResponse(String textMessage) {
    
        return textMessage;
    }
    
}
