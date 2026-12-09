package DatabaseConnection;


// IMPORT PACKAGES =========================================================== //
import CentralServer.Objects.RelationshipObject;


// IMPORT JAVA LIBRARY ======================================================= //
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;


// MAIN CLASS ================================================================ //
public class MetaDataManagement {
    
    public HashMap<String, RelationshipObject> initiateResourceRelationship() throws SQLException {
        
        HashMap<String, RelationshipObject> resourceRelationship = new HashMap<>();
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            DatabaseMetaData metaData = connection.getMetaData();
            
            try (ResultSet tables = metaData.getTables(connection.getCatalog(), null, "%", new String[] {"TABLE"})) {
            
                while (tables.next()) {
                    
                    String parentTable = null;
                    String tableName = tables.getString("TABLE_NAME");
                    String tableForeignKey = null;
                    List childrenTable = null;
                    
                    try (ResultSet foreignKeys = metaData.getImportedKeys(connection.getCatalog(), null, tableName)) {
                    
                        while (foreignKeys.next()) {
                        
                            parentTable = foreignKeys.getString("PKTABLE_NAME");
                            tableForeignKey = foreignKeys.getString("FKCOLUMN_NAME");
                        }
                    }
                    
                    try (ResultSet foreignKeys = metaData.getExportedKeys(connection.getCatalog(), null, tableName)) {
                        
                        ArrayList<String> list = new ArrayList<>();
                        
                        while (foreignKeys.next()) {
                            
                            String childName = foreignKeys.getString("FKTABLE_NAME");
                            
                            if (!list.contains(childName)) {
                            
                                list.add(foreignKeys.getString("FKTABLE_NAME"));
                            }
                        }
                        
                        if (!list.isEmpty()) childrenTable = list;
                    }
                    
                    resourceRelationship.put(tableName, new RelationshipObject(parentTable, tableName, childrenTable, tableForeignKey));
                }
            }
        }
        
        if (resourceRelationship.isEmpty()) {
            
            resourceRelationship = null;
        }
        
        return resourceRelationship;
    }
    
    
    
}
