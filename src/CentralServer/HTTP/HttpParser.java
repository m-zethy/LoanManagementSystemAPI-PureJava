package CentralServer.HTTP;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.*;
import CustomExceptions.HttpParseException;
import CentralServer.ManagementClasses.GeneralAccountManagement;
import CentralServer.Objects.ResourceObject;
import CentralServer.Route.*;
import CustomExceptions.PathStructureException;


// IMPORT JAVA LIBRARY ======================================================= //
import java.util.ArrayList;
import java.sql.SQLException;


// MAIN CLASS ================================================================ //
public class HttpParser {
    
    // INSTANCIATED VARIABLES ================================================ //
    private ResourceRelationship resourceRelationship;
    private RoutePathFinder routePathFinder;
    private GeneralAccountManagement generalAccountManagement;
    
    
    // CONSTRUCTOR =========================================================== //
    public HttpParser() throws SQLException {
        
        resourceRelationship = new ResourceRelationship();
        routePathFinder = new RoutePathFinder();
        generalAccountManagement = new GeneralAccountManagement(resourceRelationship);
    }
    
    
    // CREATE METHODS ======================================================== //
    public HttpResponse createHttpResponse(HttpRequest httpRequest) {
    
        HttpResponse httpResponse = null;
        
        String httpRequestMethodType = httpRequest.getRequestLineMethod();
        
        try {
        
            switch (httpRequestMethodType) {
        
                case "GET":
                    httpResponse = methodTypeGET(httpRequest);
                    break;

                case "POST":
                    httpResponse = methodTypePOST(httpRequest);
                    break;

                case "PUT":
                    httpResponse = methodTypePUT(httpRequest);
                    break;

                case "PATCH":
                    httpResponse = methodTypePATCH(httpRequest);
                    break;

                case "DELETE":
                    httpResponse = methodTypeDELETE(httpRequest);
                    break; 

                default:
                    throw new HttpParseException("Invalid method type.");
            }
        } catch (PathStructureException e) {
        
            e.printStackTrace();
        } catch (HttpParseException e) {
        
            e.printStackTrace();
        } catch (SQLException e) {
        
            e.printStackTrace();
        }
        
        return httpResponse;
    }
        
        
    // FIVE PATHWAY METHODS ================================================== //
    private HttpResponse methodTypeGET(HttpRequest httpRequest) throws SQLException, HttpParseException, PathStructureException {
    
        HttpResponse httpResponse = null;
        
        String resourceNameReturned = null;
        ArrayList<Integer> accountIDsReturned = null;
        
        if (httpRequest != null) {
        
            ResourceObject resourcePath = routePathFinder.getRelationshipPath(httpRequest);
            boolean childExists = true;
            
            while (childExists) {
            
                String resourceName = resourcePath.getResourceName();
                String resourceIdentifier = resourcePath.getResourceIdentifier();
                
                ArrayList<Integer> accountIDs = new ArrayList<>();
                
                if (resourceIdentifier != null) {
                    
                    Integer identifier = Integer.parseInt(resourceIdentifier);
                    accountIDs.add(identifier);
                } else {
                
                    accountIDs = accountIDsReturned;
                }
                
                resourceNameReturned = resourceName;
                
                accountIDsReturned = generalAccountManagement.getAccountIDs(accountIDs, resourceName);
                
                resourcePath = resourcePath.getResourceObject();
                
                if (resourcePath == null) childExists = false;
            }
            
            
        }
        
        return httpResponse;
    }
    
    private HttpResponse methodTypePOST(HttpRequest httpRequest) {
    
        HttpResponse httpResponse = null;
        
        
        
        return httpResponse;
    }
    
    private HttpResponse methodTypePUT(HttpRequest httpRequest) {
    
        HttpResponse httpResponse = null;
        
        
        
        return httpResponse;
    }
    
    private HttpResponse methodTypePATCH(HttpRequest httpRequest) {
    
        HttpResponse httpResponse = null;
        
        
        
        return httpResponse;
    }
    
    private HttpResponse methodTypeDELETE(HttpRequest httpRequest) {
    
        HttpResponse httpResponse = null;
        
        
        
        return httpResponse;
    }
    
    
    // PRIVATE METHODS ======================================================= //
    private ArrayList<String> getPathResource(HttpRequest httpRequest) throws HttpParseException {
    
        ArrayList<String> pathResource;
        
        String pathResourceString = httpRequest.getRequestLinePathResource();
        
        String[] pathResourceParts = pathResourceString.trim().split("/");
        
        ArrayList<String> pathResource_temp = resourceParts(pathResourceParts);
        int slashCount = characterCounter(pathResourceString, '/');
        
        if (pathResource_temp.size() != slashCount) {
        
            throw new HttpParseException("Invalid path resource structure.");
        }
        
        if (pathResource_temp.isEmpty()) {
        
            pathResource = null;
        } else {
        
            pathResource = pathResource_temp;
        }
        
        return pathResource;
    }
    
    private int characterCounter(String word, char whichCharacter) {
    
        int  characterCount = 0;
        
        for (int i = 0; i < word.length(); i++) {
        
            if (word.charAt(i) == whichCharacter) characterCount++;
        }
        
        return characterCount;
    }
    
    private ArrayList<String> resourceParts(String[] pathResourceParts) {
        
        ArrayList<String> arrayList = new ArrayList<>();
        
        for (String pathResource : pathResourceParts) {
        
            arrayList.add(pathResource);
        }
        
        return arrayList;
    }
    
}
