package CentralServer.Objects;

import CentralServer.Route.ResourceRelationship;
import java.sql.SQLException;

public class ResourceObject {
    
    private final ResourceRelationship resourceRelationship;
    
    private String resourceName;
    private String resourceIdentifier;
    private ResourceObject resourceObject;
    
    public ResourceObject(String resourceName, ResourceObject resourceObject) throws SQLException {
    
        this.resourceName = resourceName;
        this.resourceIdentifier = null;
        this.resourceObject = resourceObject;
        
        resourceRelationship = new ResourceRelationship();
    }
    
    public String getResourceParent() {
    
        String resourceName = getResourceName();
        
        RelationshipObject relationshipObject = resourceRelationship.getRelationshipObject(resourceName);
        
        return relationshipObject.getRelationshipParent();
    }
    
    public String getResourceName() {
    
        return resourceName;
    }
    
    public ResourceObject getResourceObject() {
    
        return resourceObject;
    }
    
    public String getResourceIdentifier() {
    
        return resourceIdentifier;
    }
    
    public void setResourceIdentifier(String resourceIdentifier) {
    
        this.resourceIdentifier = resourceIdentifier;
    }
    
    public void setResourceObject(ResourceObject resourceObject) {
    
        this.resourceObject = resourceObject;
    }
    
}
