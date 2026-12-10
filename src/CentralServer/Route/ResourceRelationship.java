package CentralServer.Route;

import CustomExceptions.PathStructureException;
import CentralServer.Objects.RelationshipObject;
import CentralServer.Objects.ResourceObject;
import DatabaseConnection.MetaDataManagement;
import java.sql.SQLException;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class ResourceRelationship {
    
    private HashMap<String, RelationshipObject> resourceContainer;
    private ArrayList<String> resourceNames;
    
    public ResourceRelationship() throws SQLException {
    
        resourceContainer = new HashMap<>();
        initiateResourceRelationship();
        //initiateRelationshipContainer();  
    }
    
    private void initiateResourceRelationship() throws SQLException {
    
        MetaDataManagement management = new MetaDataManagement();
        
        this.resourceContainer = management.initiateResourceRelationship();
    }
    
    private void initiateRelationshipContainer() {
    
        resourceContainer.put("borrowers", 
                new RelationshipObject(
                        null, 
                        "borrowers", 
                        List.of("loans"), 
                        null
                )
        );
        
        resourceContainer.put("loans", 
                new RelationshipObject(
                        "borrowers", 
                        "loans", 
                        List.of("payments"), 
                        "loanBorrowerID"
                )
        );
        
        resourceContainer.put("payments", 
                new RelationshipObject(
                        "loans", 
                        "payments", 
                        List.of("sampleA", "sampleX"), 
                        "paymentLoanID"
                )
        );
        
        resourceContainer.put("sampleA", 
                new RelationshipObject(
                        "payments", 
                        "sampleA", 
                        List.of("sampleB", "sampleC"), 
                        "sampleAPaymentID"
                )
        );
        
        resourceContainer.put("sampleB", 
                new RelationshipObject(
                        "sampleA", 
                        "sampleB", 
                        null, 
                        "sampleBSampleAID"
                )
        );
        
        resourceContainer.put("sampleC", 
                new RelationshipObject(
                        "sampleA", 
                        "sampleC", 
                        null, 
                        "sampleCSampleAID"
                )
        );
        
        resourceContainer.put("sampleX", 
                new RelationshipObject(
                        "payments", 
                        "sampleX", 
                        List.of("sampleY", "sampleZ"), 
                        "sampleXPaymentID"
                )
        );
        
        resourceContainer.put("sampleY", 
                new RelationshipObject(
                        "sampleX", 
                        "sampleY", 
                        null, 
                        "sampleYSampleXID"
                )
        );
        
        resourceContainer.put("sampleZ", 
                new RelationshipObject(
                        "sampleX", 
                        "sampleZ", 
                        null, 
                        "sampleZSampleXID"
                )
        );
    }
    
    public void setResourceNames(ArrayList<String> resourceNames) {
    
        this.resourceNames = resourceNames;
    }
    
    public void resourceNamesValidator(ArrayList<String> resourceNames) throws PathStructureException {
    
        for (String resourceName : resourceNames) {
        
            if (!resourceContainer.containsKey(resourceName)) throw new PathStructureException("Invalid requested resource names.");
        }
    }
    
    public boolean removeResourceName(String resourceName) {
    
        return resourceNames.remove(resourceName);
    }
    
    public boolean resourceNamesIsEmpty() {
    
        return resourceNames.isEmpty();
    }
    
    public RelationshipObject getRelationshipObject(String resourceName) {
    
        return resourceContainer.get(resourceName);
    }
    
    public String getResourceNameWithIndex(int index) {
    
        return resourceNames.get(index);
    }
    
    public String removeResourceNameWithIndex(int index) {
    
        return resourceNames.remove(index);
    }
    
    public ResourceObject getRelationshipPath(ArrayList<String> resourceNames) throws SQLException, PathStructureException {
        
        resourceNamesValidator(resourceNames);
        
        ResourceObject relationshipPath = null;     
        
        setResourceNames(resourceNames);
        
        RelationshipObject relationshipObject = resourceContainer.get(this.resourceNames.get(0));       
        
        if (relationshipObject == null) {
        
            throw new PathStructureException("Invalid resource name.");
        }
        
        this.resourceNames.remove(0);
        
        ResourceObject relationshipPath_tempA = getParentSideRelationshipPath(relationshipObject);
        ResourceObject relationshipPath_tempB = getChildrenSideRelationshipPath(relationshipObject, null);
        
        if (this.resourceNames.isEmpty()) {
        
            ResourceObject originalResourceObject = getLeafResourceObject(relationshipPath_tempA);
            originalResourceObject.setResourceObject(relationshipPath_tempB);
            
            relationshipPath = relationshipPath_tempA;
        } else {
        
            throw new PathStructureException("Resource path requested doesn't exists.");
        }
        
        return relationshipPath;
    }
    
    public ResourceObject getParentSideRelationshipPath(RelationshipObject relationshipObject) throws SQLException {
        
        ResourceObject relationshipPath_temp = new ResourceObject(relationshipObject.getRelationshipResource(), null);
        
        ResourceObject relationshipPath = relationshipPath_temp;
        
        RelationshipObject relationshipObject_temp = relationshipObject;
        
        boolean parentExists = false;
        
        do {
            
            if (this.resourceNames.isEmpty()) {
                return relationshipPath;
            }
            
            String resourceParent = relationshipObject_temp.getRelationshipParent();
            
            if (resourceParent == null) {
            
                parentExists = false;                
                continue;
            }
            
            ResourceObject newResourceObject = new ResourceObject(resourceParent, relationshipPath_temp);
            relationshipPath_temp = newResourceObject;
            
            if (this.resourceNames.remove(resourceParent) == true) {
            
                relationshipPath = relationshipPath_temp;
            }
            
            relationshipObject_temp = resourceContainer.get(resourceParent);
            parentExists = true;
        } while (parentExists);
        
        return relationshipPath;
    }
    
    public ResourceObject getChildrenSideRelationshipPath(RelationshipObject relationshipObject, ResourceObject resourceObject) throws SQLException, PathStructureException {
        
        List<String> resourceChildren = relationshipObject.getRelationshipChilds();
        
        if (resourceChildren != null) {
        
            for (String resourceChild : resourceChildren) {
        
                RelationshipObject relationshipObjectChild = resourceContainer.get(resourceChild);

                if (relationshipObjectChild == null) throw new PathStructureException("Mismatched from resource container.");

                ResourceObject resourceObjectReturned = getChildrenSideRelationshipPath(relationshipObjectChild, null);

                if (resourceObjectReturned == null) {

                    if (resourceNames.remove(resourceChild) == true) {
                    
                        resourceObject = new ResourceObject(resourceChild, null);
                        break;
                    } 
                } else {
                
                    resourceObject = new ResourceObject(resourceChild, resourceObjectReturned);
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
    
    public RelationshipObject getRelationshipObject_TestingPurposes(String resourceName) {
    
        return resourceContainer.get(resourceName);
    }
    
    public void setResourceNames_TestingPurposes(ArrayList<String> resourceNames_temp) {
    
        this.resourceNames = resourceNames_temp;
    }
    
    public void printObjectReturned_TestingPurposes(ResourceObject resourceObject) {
    
        if (resourceObject == null) {
        
            System.out.println("The object is null");
        } else {
        
            while (resourceObject != null) {
                
                System.out.println("Resource Parent: " + resourceObject.getResourceParent());
                System.out.println("Resource Name: " + resourceObject.getResourceName());
                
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
    
    public boolean resourceContainerContains(String word) {
    
        return resourceContainer.containsKey(word);
    }
    
}