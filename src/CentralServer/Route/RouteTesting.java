package CentralServer.Route;

import CentralServer.HTTP.HttpRequest;
import CentralServer.Objects.RelationshipObject;
import CentralServer.Objects.ResourceObject;
import CustomExceptions.PathStructureException;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RouteTesting {
    
    /*
    public static void main (String[] args) {
        
        int whichOne = 3;
        
        ResourceRelationship resourceRelationship = new ResourceRelationship();
        
        RelationshipObject sampleRelationshipObject = resourceRelationship.getRelationshipObject("loans");
        
        ArrayList<String> array = new ArrayList<>();
        array.add("sampleA");
        array.add("sampleB");
        array.add("payments");
        resourceRelationship.setResourceNames_TestingPurposes(array);
        
        switch (whichOne) {
        
            case 1:
                try {
        
                    resourceRelationship.printObjectReturned_TestingPurposes(resourceRelationship.getChildrenSideRelationshipPath(sampleRelationshipObject, null));
                } catch (PathStructureException e) {

                    System.err.println("Error occured during testing.");
                }
                break;
                
            case 2:
                resourceRelationship.printObjectReturned_TestingPurposes(resourceRelationship.getParentSideRelationshipPath(sampleRelationshipObject));
                break;
                
            case 3:
                ArrayList<String> arraysample = new ArrayList<>();
                arraysample.add("borrowers");
                arraysample.add("sampleY");
                arraysample.add("sampleA");
                
                try {
                
                    resourceRelationship.printObjectReturned_TestingPurposes(resourceRelationship.getRelationshipPath(arraysample));
                } catch (PathStructureException e) {
                
                    System.err.println("Error occured during testing: " + e.getMessage());
                }
        }
        
        
    }
    */
    
    
    public static void main (String[] args) throws SQLException {
    
        RoutePathFinder routePathFinder = new RoutePathFinder();
        
        HttpRequest httpRequest = new HttpRequest("GET /api/borrowers/payments/3 HTTP/1.1", null, null, null, null, null, null, null);
        
        try {
        
            printObjectReturned_TestingPurposes(routePathFinder.getRelationshipPath(httpRequest));
        } catch (PathStructureException e) {
        
            System.err.println("Error occured: " + e.getMessage());
        }
    }
    
    
    /*
    public static void main (String[] args) throws PathStructureException {
    
        RoutePathFinder routePathFinder = new RoutePathFinder();
        
        HttpRequest httpRequest = new HttpRequest("GET /api/borrowers/5/loans/3 HTTP/1.1", null, null, null, null, null, null, null);
        
        ArrayList<String> dividedRequestPath = routePathFinder.divideRequestPath(httpRequest);
        System.out.print("Divided Request Path: ");
        for (String parts : dividedRequestPath) {
        
            System.out.print(parts + "   ");
        }
        
        ArrayList<String> resourceParts = routePathFinder.getObjectFromArray(dividedRequestPath, "/", false);
        System.out.print("\n\nResource Parts: ");
        for (String parts : resourceParts) {
        
            System.out.print(parts + "   ");
        }
        
        ArrayList<String> array = new ArrayList<>();
        array.add("api");
        array.add("borrowers");
        array.add("5");
        array.add("loans");
        array.add("3");
        
        HashMap<String, String> hashMap = routePathFinder.initialResourceMap(resourceParts);
        System.out.println("\n\nResource Map: ");
        for (String key : hashMap.keySet()) {
        
            System.out.println(key + " = " + hashMap.get(key));
        }
    }
    */
    
    
    /*
    public static void main (String[] args) throws PathStructureException {
    
        try {
        
            RoutePathFinder routePathFinder = new RoutePathFinder();
        
            HttpRequest httpRequest = new HttpRequest("GET /api/borrowers/4/loans/ HTTP/1.1", null, null, null, null, null, null, null);

            ArrayList<String> arrayList = routePathFinder.divideRequestPath(httpRequest);

            System.out.println("Request Path: " + httpRequest.getRequestLinePathResource());
            System.out.println();
            System.out.println("Divided Request Path:");

            for (String parts : arrayList) {

                System.out.println(parts);
            }
            
            System.out.println();
            
            ArrayList<String> arrayA = routePathFinder.getObjectFromArray(arrayList, "/", true);
            ArrayList<String> arrayB = routePathFinder.getObjectFromArray(arrayList, "/", false);
            
            System.out.print("Counter A: ");
            
            for (String parts : arrayA) {
            
                System.out.print(parts + "   ");
            }
            
            System.out.println();
            System.out.print("Counter B: ");
            
            for (String parts : arrayB) {
            
                System.out.print(parts + "   ");
            }
        } catch (PathStructureException e) {
        
            System.err.println("Error: " + e.getMessage());
        }
    }
    */
    
    public static void printObjectReturned_TestingPurposes(ResourceObject resourceObject) {
    
        if (resourceObject == null) {
        
            System.out.println("The object is null");
        } else {
        
            while (resourceObject != null) {
                
                System.out.println("Resource Parent: " + resourceObject.getResourceParent());
                System.out.println("Resource Name: " + resourceObject.getResourceName());
                System.out.println("Resource Identifier: " + resourceObject.getResourceIdentifier());
                
                if (resourceObject.getResourceObject() != null) {
                
                    System.out.println("Resource Child: " + resourceObject.getResourceObject().getResourceName());
                } else {
                
                    System.out.println("Resource Child: NULL");
                }
                
                System.out.println();
                resourceObject = resourceObject.getResourceObject();
            }
        }
    }
    
}
