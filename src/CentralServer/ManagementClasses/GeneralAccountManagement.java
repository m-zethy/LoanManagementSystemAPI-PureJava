package CentralServer.ManagementClasses;


// IMPORT PACKAGES =========================================================== //
import CentralServer.Route.ResourceRelationship;
import CentralServer.DomainClasses.*;
import CustomExceptions.PathStructureException;
import DatabaseConnection.*;


// IMPORT JAVA LIBRARY ======================================================= //
import java.sql.SQLException;
import java.util.ArrayList;


// MAIN CLASS ================================================================ //
public class GeneralAccountManagement {
    
    private ResourceRelationship resourceRelationship;
    
    public GeneralAccountManagement(ResourceRelationship resourceRelationship) {
    
        this.resourceRelationship = resourceRelationship;
    }
    
    public <T extends AccountInterface> ArrayList<T> getAccounts(
            ArrayList<Integer> accountIDs, 
            AccountDataManagementInterface<T> accountType
    ) throws SQLException {
        
        return accountType.getAccounts(accountIDs);
    }
    
    public ArrayList<Integer> getAccountIDs(ArrayList<Integer> resourceParentsIDs, String resourceNames) throws SQLException, PathStructureException {
        
        AccountDataManagementInterface<?> accountType = getAccountDataManagement(resourceNames);
        
        return accountType.getAccountIDs(resourceRelationship.getRelationshipObject(resourceNames).getParentForeignKeyFieldName(), resourceParentsIDs);
    }
    
    private AccountDataManagementInterface<?> getAccountDataManagement(String resourceName) throws PathStructureException {
                
        switch (resourceName) {
            
            case "borrowers":
                return new BorrowerDataManagement();
                
            case "loans":
                return new LoanDataManagement();
                
            case "payments":
                return new PaymentDataManagement();
                
            default:
                throw new PathStructureException("Invalid resource name.");
        }
    }
    
}