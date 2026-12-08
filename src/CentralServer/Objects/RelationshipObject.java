package CentralServer.Objects;

import java.util.List;

public class RelationshipObject {
    
    private String relationshipParent;
    private String relationshipResource;
    private List<String> relationshipChilds;
    private String parentForeignKeyFieldName;
    
    public RelationshipObject(
            String relationshipParent, 
            String relationshipResource, 
            List<String> relationshipChilds, 
            String parentForeignKeyFieldName
    ) {

        this.relationshipParent = relationshipParent;
        this.relationshipResource = relationshipResource;
        this.relationshipChilds = relationshipChilds;
        this.parentForeignKeyFieldName = parentForeignKeyFieldName;
    }
    
    public String getRelationshipParent() {
        
        return relationshipParent;
    }
    
    public String getRelationshipResource() {
    
        return relationshipResource;
    }
    
    public List<String> getRelationshipChilds() {

        return relationshipChilds;
    }
    
    public String getParentForeignKeyFieldName() {
        
        return parentForeignKeyFieldName;
    }
    
}
