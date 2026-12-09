package DatabaseConnection;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.AccountInterface;


// IMPORT JAVA LIBRARY ======================================================= //
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public interface AccountDataManagementInterface<T extends AccountInterface> {
    
    // METHODS FOR RETRIEVING WHOLE DATABASE ================================= //
    HashMap<Integer, T> getDatabase() throws SQLException;
    
    
    // METHODS FOR RETRIEVING ACCOUNT USING ID =============================== //
    <T> T getAccount(int accountID) throws SQLException;
    
    ArrayList<T> getAccounts(ArrayList<Integer> accountIDs) throws SQLException;
    
    
    // METHODS FOR RETRIVING ACCOUNT ID USING PARENT IDS ===================== //
    ArrayList<Integer> getAccountIDs(String resourceParentForeignKeyFieldName, ArrayList<Integer> resourceParentIDs) throws SQLException;
    
}
