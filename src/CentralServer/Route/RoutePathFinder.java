package CentralServer.Route;


// IMPORT PACKAGES =========================================================== //
import CentralServer.Objects.RelationshipObject;
import CentralServer.Objects.ResourceObject;
import CentralServer.HTTP.HttpRequest;
import CustomExceptions.PathStructureException;
import java.sql.SQLException;


// IMPORT JAVA LIBRARY ======================================================= //
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;


// MAIN CLASS ================================================================ //
public class RoutePathFinder {
    
    // INSTANTIATION VARIABLES =============================================== //
    private ResourceRelationship resourceRelationship;
    
    
    // CONSTRUCTOR =========================================================== //
    public RoutePathFinder() throws SQLException {
    
        resourceRelationship = new ResourceRelationship();
    }
    
    
    // PUBLIC METHODS ======================================================== //    
    public ResourceObject getRelationshipPath(HttpRequest httpRequest) throws SQLException, PathStructureException {
        
        ArrayList<String> dividedRequestPath = divideRequestPath(httpRequest);
        
        int countA = objectCounterFormArray(dividedRequestPath, "/", true);
        int countB = objectCounterFormArray(dividedRequestPath, "/", false);        
        if (countA != countB) throw new PathStructureException("Invalid path resource structure. Unequal count.");
        
        HashMap<String, String> resourceMap = initialResourceMap(getObjectFromArray(dividedRequestPath, "/", false));
        ArrayList<String> resourceNames = getResourceNames(getObjectFromArray(dividedRequestPath, "/", false));
        
        if (resourceMap.size() != resourceNames.size()) throw new PathStructureException("Invalid paath resource structure. Hash  size is unequal to array size.");
        
        resourceRelationship.resourceNamesValidator(resourceNames);
        
        ResourceObject relationshipPath = null;     
        
        resourceRelationship.setResourceNames(resourceNames);
        
        RelationshipObject relationshipObject = resourceRelationship.getRelationshipObject(resourceRelationship.getResourceNameWithIndex(0));       
        
        if (relationshipObject == null) {
        
            throw new PathStructureException("Invalid resource name.");
        }
        
        resourceRelationship.removeResourceNameWithIndex(0);
        
        ResourceObject relationshipPath_tempA = getParentSideRelationshipPath(relationshipObject, resourceMap);
        ResourceObject relationshipPath_tempB = getChildrenSideRelationshipPath(relationshipObject, null, resourceMap);
        
        if (resourceRelationship.resourceNamesIsEmpty()) {
        
            ResourceObject originalResourceObject = getLeafResourceObject(relationshipPath_tempA);
            originalResourceObject.setResourceObject(relationshipPath_tempB);
            
            relationshipPath = relationshipPath_tempA;
        } else {
        
            throw new PathStructureException("Resource path requested doesn't exists.");
        }
        
        return relationshipPath;
    }
    
    
    // PRIVATE METHODS ======================================================= //
    private ResourceObject getParentSideRelationshipPath(RelationshipObject relationshipObject, HashMap<String, String> resourceMap) throws SQLException {
        
        ResourceObject relationshipPath_temp = new ResourceObject(relationshipObject.getRelationshipResource(), null);
        relationshipPath_temp.setResourceIdentifier(resourceMap.get(relationshipObject.getRelationshipResource()));
        
        ResourceObject relationshipPath = relationshipPath_temp;
        
        RelationshipObject relationshipObject_temp = relationshipObject;
        
        boolean parentExists = false;
        
        do {
            
            if (resourceRelationship.resourceNamesIsEmpty()) {
                return relationshipPath;
            }
            
            String resourceParent = relationshipObject_temp.getRelationshipParent();
            
            if (resourceParent == null) {
            
                parentExists = false;                
                continue;
            }
            
            ResourceObject newResourceObject = new ResourceObject(resourceParent, relationshipPath_temp);
            newResourceObject.setResourceIdentifier(resourceMap.get(resourceParent));
            relationshipPath_temp = newResourceObject;
            
            if (resourceRelationship.removeResourceName(resourceParent) == true) {
            
                relationshipPath = relationshipPath_temp;
            }
            
            relationshipObject_temp = resourceRelationship.getRelationshipObject(resourceParent);
            parentExists = true;
        } while (parentExists);
        
        return relationshipPath;
    }
    
    private ResourceObject getChildrenSideRelationshipPath(RelationshipObject relationshipObject, ResourceObject resourceObject, HashMap<String, String> resourceMap) throws SQLException, PathStructureException {
        
        List<String> resourceChildren = relationshipObject.getRelationshipChilds();
        
        if (resourceChildren != null) {
        
            for (String resourceChild : resourceChildren) {
        
                RelationshipObject relationshipObjectChild = resourceRelationship.getRelationshipObject(resourceChild);

                if (relationshipObjectChild == null) throw new PathStructureException("Mismatched from resource container.");

                ResourceObject resourceObjectReturned = getChildrenSideRelationshipPath(relationshipObjectChild, null, resourceMap);

                if (resourceObjectReturned == null) {

                    if (resourceRelationship.removeResourceName(resourceChild) == true) {
                    
                        resourceObject = new ResourceObject(resourceChild, null);
                        resourceObject.setResourceIdentifier(resourceMap.get(resourceChild));
                        break;
                    } 
                } else {
                
                    resourceObject = new ResourceObject(resourceChild, resourceObjectReturned);
                    resourceObject.setResourceIdentifier(resourceMap.get(resourceChild));
                }
            }
        }
        
        return resourceObject;
    }
    
    private ResourceObject getLeafResourceObject(ResourceObject relationshipPath) {

        ResourceObject resourceObject = relationshipPath;

        while (resourceObject.getResourceObject() != null) {
            resourceObject = resourceObject.getResourceObject();
        }

        return resourceObject;
    }
    
    public ArrayList<String> divideRequestPath(HttpRequest httpRequest) throws PathStructureException {
        
        ArrayList<String> arrayList = new ArrayList<>();
        
        String resourcePath = httpRequest.getRequestLinePathResource();
        
        String word = "";
        
        for (int i = 0; i < resourcePath.length(); i++) {
            
            if (resourcePath.charAt(i) == '/') {

                if (!word.isBlank()) {
                
                    arrayList.add(word);
                    word = "";
                }
                
                if (i == resourcePath.length() - 1) {
                
                    throw new PathStructureException("Invalid path resource structure.");
                } else {
                
                    arrayList.add("/");
                }
            } else {

                if (i == resourcePath.length() - 1) {
                
                    word = word + resourcePath.charAt(i);
                    arrayList.add(word);
                } else {
                
                    word = word + String.valueOf(resourcePath.charAt(i));
                }
            }
        }
        
        return arrayList;
    }
    
    public int objectCounterFormArray(ArrayList<String> array, String object, boolean countMethod) {
    
        int objectCounterA = 0;
        int objectCounterB = 0;
        
        for (String arrayPart : array) {
        
            if (arrayPart.equals(object)) objectCounterA++;
            else objectCounterB++;
        }
        
        if (countMethod) return objectCounterA;
        else return objectCounterB;
    }
    
    public ArrayList<String> getObjectFromArray(ArrayList<String> array, String object, boolean countMethod) {
    
        ArrayList<String> arrayA = new ArrayList<>();
        ArrayList<String> arrayB = new ArrayList<>();
        
        for (String arrayPart : array) {
        
            if (arrayPart.equals(object)) arrayA.add(arrayPart);
            else arrayB.add(arrayPart);
        }
        
        if (countMethod) {
        
            if (arrayA.isEmpty()) return null;
            else return arrayA;
        } else {
        
            if (arrayB.isEmpty()) return null;
            else return arrayB;
        }
    }
    
    public HashMap<String, String> initialResourceMap(ArrayList<String> resourceParts) {
    
        HashMap<String, String> resourceMap = new HashMap<>();
        
        for (int i = 0; i < resourceParts.size(); i++) {
        
            if (resourceRelationship.resourceContainerContains(resourceParts.get(i))) {
            
                if (!resourceRelationship.resourceContainerContains(resourceParts.get(i + 1))) {
                
                    resourceMap.put(resourceParts.get(i), resourceParts.get(i + 1));
                } else {
                
                    resourceMap.put(resourceParts.get(i), null);
                }
            }
        }
        
        if (resourceMap.isEmpty()) return null;
        else return resourceMap;
    }
    
    public ArrayList<String> getResourceNames(ArrayList<String> resourceParts) {
    
        ArrayList<String> arrayList = new ArrayList<>();
        
        for (String part : resourceParts) {
        
            if (resourceRelationship.resourceContainerContains(part)) {
            
                arrayList.add(part);
            }
        }
        
        if (arrayList.isEmpty()) return null;
        else return arrayList;
    }
    
}
