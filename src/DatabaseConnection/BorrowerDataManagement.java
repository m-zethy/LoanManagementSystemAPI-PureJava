package DatabaseConnection;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.BorrowerAccount;


// IMPORT JAVA LIBRARY (SQL) ================================================= //
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Timestamp;


// IMPORT JAVA LIBRARY ======================================================= //
import java.util.ArrayList;
import java.util.HashMap;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;


// MAIN CLASS ================================================================ //
public class BorrowerDataManagement implements AccountDataManagementInterface<BorrowerAccount> {
    
    // MAIN VARIABLES ======================================================== //
    private HashMap<Integer, BorrowerAccount> borrowerContainer;
    private BorrowerAccount borrower;
    
    
    // CONSTRUCTOR =========================================================== //
    public BorrowerDataManagement() {}
    
    
    // GETTER METHODS ======================================================== //
    @Override
    public HashMap<Integer, BorrowerAccount> getDatabase() throws SQLException {
        
        borrowerContainer = new HashMap<>();
        
        String sql = """
                     SELECT *
                     FROM borrowers
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet result = pstmt.executeQuery()
        ) {
        
            while (result.next()) {
            
                int borrowerID = result.getInt("borrowerID");
                String borrowerName = result.getString("borrowerName");
                
                java.sql.Date sqlBorrowerBirthday = result.getDate("borrowerBirthday");
                LocalDate borrowerBirthday = sqlBorrowerBirthday.toLocalDate();
                
                String sqlBorrowerGender = result.getString("borrowerGender");
                char borrowerGender = (sqlBorrowerGender != null) ? sqlBorrowerGender.charAt(0) : '\0';
                
                String borrowerAddress = result.getString("borrowerAddress");
                String borrowerPhoneNo = result.getString("borrowerPhoneNo");
                String borrowerEmailAddress = result.getString("borrowerEmailAddress");
                String borrowerStatus = result.getString("borrowerStatus");
                
                Timestamp sqlBorrowerDateOfCreation = result.getTimestamp("borrowerDateOfCreation");
                LocalDateTime borrowerDateOfCreation = (sqlBorrowerDateOfCreation != null) ? sqlBorrowerDateOfCreation.toLocalDateTime() : null;
                
                Timestamp sqlBorrwerLatestUpdate = result.getTimestamp("borrowerLatestUpdate");
                LocalDateTime borrwerLatestUpdate = (sqlBorrwerLatestUpdate != null) ? sqlBorrwerLatestUpdate.toLocalDateTime() : null;
                
                BorrowerAccount borrower = new BorrowerAccount(
                        borrowerID,
                        borrowerName,
                        borrowerBirthday,
                        borrowerGender,
                        borrowerAddress,
                        borrowerPhoneNo,
                        borrowerEmailAddress,
                        borrowerStatus,
                        borrowerDateOfCreation,
                        borrwerLatestUpdate
                );
                
                borrowerContainer.put(borrowerID, borrower);
            }
            
            return borrowerContainer;    
        }
    }
    
    @Override
    public BorrowerAccount getAccount(int borrowerID_temp) throws SQLException {
            
        String sql = """
                     SELECT *
                     FROM borrowers
                     WHERE borrowerID = ?
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)
        ) {
            
            pstmt.setInt(1, borrowerID_temp);
            
            try (ResultSet result = pstmt.executeQuery()) {
            
                if (!result.next()) {
            
                    throw new SQLException("Borrower not found.");
                }

                int borrowerID = result.getInt("borrowerID");
                String borrowerName = result.getString("borrowerName");

                java.sql.Date sqlBorrowerBirthday = result.getDate("borrowerBirthday");
                LocalDate borrowerBirthday = sqlBorrowerBirthday.toLocalDate();

                String sqlBorrowerGender = result.getString("borrowerGender");
                char borrowerGender = (sqlBorrowerGender != null) ? sqlBorrowerGender.charAt(0) : '\0';

                String borrowerAddress = result.getString("borrowerAddress");
                String borrowerPhoneNo = result.getString("borrowerPhoneNo");
                String borrowerEmailAddress = result.getString("borrowerEmailAddress");
                String borrowerStatus = result.getString("borrowerStatus");

                Timestamp sqlBorrowerDateOfCreation = result.getTimestamp("borrowerDateOfCreation");
                LocalDateTime borrowerDateOfCreation = (sqlBorrowerDateOfCreation != null) ? sqlBorrowerDateOfCreation.toLocalDateTime() : null;

                Timestamp sqlBorrwerLatestUpdate = result.getTimestamp("borrowerLatestUpdate");
                LocalDateTime borrwerLatestUpdate = (sqlBorrwerLatestUpdate != null) ? sqlBorrwerLatestUpdate.toLocalDateTime() : null;

                borrower = new BorrowerAccount(
                        borrowerID,
                        borrowerName,
                        borrowerBirthday,
                        borrowerGender,
                        borrowerAddress,
                        borrowerPhoneNo,
                        borrowerEmailAddress,
                        borrowerStatus,
                        borrowerDateOfCreation,
                        borrwerLatestUpdate
                );

                return borrower;
            }
        }
    }
    
    @Override
    public ArrayList<BorrowerAccount> getAccounts(ArrayList<Integer> borrowerIDs_temp) throws SQLException {
        
        ArrayList<BorrowerAccount> borrowerContainer = new ArrayList<>();
        
        String placeholder = String.join(", ", Collections.nCopies(borrowerIDs_temp.size(), "?"));
        
        String sql = """
                     SELECT *
                     FROM borrowers
                     WHERE borrowerID IN (%s)
                     """.formatted(placeholder);
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)
        ) {
            
            for (int i = 0; i < borrowerIDs_temp.size(); i++) {
            
                pstmt.setInt(i + 1, borrowerIDs_temp.get(i));
            }
            
            try (ResultSet result = pstmt.executeQuery()) {

                while (result.next()) {
                
                    int borrowerID = result.getInt("borrowerID");
                    String borrowerName = result.getString("borrowerName");

                    java.sql.Date sqlBorrowerBirthday = result.getDate("borrowerBirthday");
                    LocalDate borrowerBirthday = sqlBorrowerBirthday.toLocalDate();

                    String sqlBorrowerGender = result.getString("borrowerGender");
                    char borrowerGender = (sqlBorrowerGender != null) ? sqlBorrowerGender.charAt(0) : '\0';

                    String borrowerAddress = result.getString("borrowerAddress");
                    String borrowerPhoneNo = result.getString("borrowerPhoneNo");
                    String borrowerEmailAddress = result.getString("borrowerEmailAddress");
                    String borrowerStatus = result.getString("borrowerStatus");

                    Timestamp sqlBorrowerDateOfCreation = result.getTimestamp("borrowerDateOfCreation");
                    LocalDateTime borrowerDateOfCreation = (sqlBorrowerDateOfCreation != null) ? sqlBorrowerDateOfCreation.toLocalDateTime() : null;

                    Timestamp sqlBorrwerLatestUpdate = result.getTimestamp("borrowerLatestUpdate");
                    LocalDateTime borrwerLatestUpdate = (sqlBorrwerLatestUpdate != null) ? sqlBorrwerLatestUpdate.toLocalDateTime() : null;

                    BorrowerAccount borrower = new BorrowerAccount(
                            borrowerID,
                            borrowerName,
                            borrowerBirthday,
                            borrowerGender,
                            borrowerAddress,
                            borrowerPhoneNo,
                            borrowerEmailAddress,
                            borrowerStatus,
                            borrowerDateOfCreation,
                            borrwerLatestUpdate
                    );
                    
                    borrowerContainer.add(borrower);
                }
            }
        }
        
        return borrowerContainer.isEmpty() ? null : borrowerContainer;
    }
    
    @Override
    public ArrayList<Integer> getAccountIDs(String resourceParentForeignKeyFieldName, ArrayList<Integer> resourceParentIDs) throws SQLException {
    
        ArrayList<Integer> borrowerIDs = null;
        
        if (resourceParentIDs == null || resourceParentForeignKeyFieldName == null) {
        
            borrowerIDs = getAllBorrowerIDs();
        } else {
        
            borrowerIDs = getBorrowerIDsWithParentIDs(resourceParentForeignKeyFieldName, resourceParentIDs);
        }
        
        return borrowerIDs;
    }
    
    public ArrayList<Integer> getAllBorrowerIDs() throws SQLException {
        
        ArrayList<Integer> borrowerIDs = new ArrayList<>();
        
        String sql = """
                     SELECT borrowerID
                     FROM borrowers
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet result = pstmt.executeQuery()
        ) {
        
            while (result.next()) {
                    
                borrowerIDs.add(result.getInt("borrowerID"));
            }
        }
        
        return borrowerIDs.isEmpty() ? null : borrowerIDs;
    }
    
    private ArrayList<Integer> getBorrowerIDsWithParentIDs(String parentForeignKey, ArrayList<Integer> resourceParentIDs) throws SQLException {
    
        ArrayList<Integer> borrowerIDs = new ArrayList<>();
        
        String placeholder = String.join(", ", Collections.nCopies(resourceParentIDs.size(), "?"));
        
        String sql = """
                     SELECT borrowerID
                     FROM borrowers
                     WHERE %s IN (%s)
                     """.formatted(parentForeignKey, placeholder);
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
        
            for (int i = 0; i < resourceParentIDs.size(); i++) {
            
                pstmt.setInt(i + 1, resourceParentIDs.get(i));
            }

            try (ResultSet result = pstmt.executeQuery()) {

                while(result.next()) {

                    borrowerIDs.add(result.getInt("borrowerID"));
                }
            }
            
        }
        
        return borrowerIDs.isEmpty() ? null : borrowerIDs;
    }
    
    // INSERT & DELETE METHODS =============================================== //
    public int insertBorrower(
            String borrowerName_temp,
            LocalDate borrowerBirthday_temp,
            char borrowerGender_temp,
            String borrowerAddress_temp,
            String borrowerPhoneNo_temp,
            String borrowerEmailAddress_temp
    ) throws SQLException {
    
        String sql = """
                     INSERT INTO borrowers (
                        borrowerName,
                        borrowerBirthday,
                        borrowerGender,
                        borrowerAddress,
                        borrowerPhoneNo,
                        borrowerEmailAddress
                     ) VALUES (?, ?, ?, ?, ?, ?)
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
        
            pstmt.setString(1, borrowerName_temp);
            pstmt.setDate(2, java.sql.Date.valueOf(borrowerBirthday_temp));
            pstmt.setString(3, String.valueOf(borrowerGender_temp));
            pstmt.setString(4, borrowerAddress_temp);
            pstmt.setString(5, borrowerPhoneNo_temp);
            pstmt.setString(6, borrowerEmailAddress_temp);
            
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
            
                if (generatedKeys.next()) {
                
                    int generatedID = generatedKeys.getInt(1);
                    
                    return generatedID;
                }
            }
        }
        
        return -1;
    }
    
    public void deleteBorrower(int borrowerID_temp) throws SQLException {
    
        String sql = """
                     DELETE FROM borrowers
                     WHERE borrowerID = ?
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)
        ) {
        
            pstmt.setInt(1, borrowerID_temp);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
            
                throw new SQLException("Borrower not found to be deleted.");
            }
        }
    }
    
    
    // UPDATE METHODS ======================================================== //
    public void updateBorrowerName(
            int borrowerID_temp, 
            String newBorrowerName_temp, 
            String modifiedBy_temp
    ) throws SQLException {

        String sql_0 = """
                       SELECT borrowerName
                       FROM borrowers
                       WHERE borrowerID = ?
                       FOR UPDATE
                       """;

        String sql_1 = """
                       UPDATE borrowers
                       SET borrowerName = ?,
                           borrowerLatestUpdate = CURRENT_TIMESTAMP
                       WHERE borrowerID = ?
                       """;

        String sql_2 = """
                       INSERT INTO borrower_change_sets (
                           BCSBorrowerID,
                           BCSModifiedBy
                       ) VALUES (?, ?)
                       """;

        String sql_3 = """
                       INSERT INTO borrower_audit_logs (
                           BAL_BCSSetID,
                           BALFieldChanged,
                           BALOldValue,
                           BALNewValue
                       ) VALUES (?, ?, ?, ?)
                       """;

        try (Connection connection = MainDatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {

                    pstmt.setInt(1, borrowerID_temp);

                    try (ResultSet result = pstmt.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException("Borrower not found.");
                        }

                        oldValue = result.getString("borrowerName");
                    }
                }

                if (java.util.Objects.equals(oldValue, newBorrowerName_temp)) {
                    connection.rollback();
                    return;
                }

                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {

                    pstmt.setString(1, newBorrowerName_temp);
                    pstmt.setInt(2, borrowerID_temp);

                    pstmt.executeUpdate();
                }

                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2, Statement.RETURN_GENERATED_KEYS)) {

                    pstmt.setInt(1, borrowerID_temp);
                    pstmt.setString(2, (modifiedBy_temp == null || modifiedBy_temp.isBlank()) ? null : modifiedBy_temp);
                    pstmt.executeUpdate();

                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {

                        if (!generatedKeys.next()) {
                            throw new SQLException("Failed to generate change set ID.");
                        }

                        generatedKey = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement pstmt = connection.prepareStatement(sql_3)) {

                    pstmt.setInt(1, generatedKey);
                    pstmt.setString(2, "borrower.borrowerName");
                    pstmt.setString(3, oldValue);
                    pstmt.setString(4, newBorrowerName_temp);

                    pstmt.executeUpdate();
                }
                
                connection.commit();
            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
    
    public void updateBorrowerAddress(int borrowerID_temp, String newBorrowerAddress_temp_parameter, String modifiedBy_temp) throws SQLException {
        
        String newBorrowerAddress_temp = (newBorrowerAddress_temp_parameter == null || newBorrowerAddress_temp_parameter.isBlank()) ? null : newBorrowerAddress_temp_parameter;
        
        String sql_0 = """
                       SELECT borrowerAddress
                       FROM borrowers
                       WHERE borrowerID = ?
                       FOR UPDATE
                       """;
        
        String sql_1 = """
                       UPDATE borrowers
                       SET borrowerAddress = ?,
                           borrowerLatestUpdate = CURRENT_TIMESTAMP
                       WHERE borrowerID = ?
                       """;
        
        String sql_2 = """
                       INSERT INTO borrower_change_sets (
                            BCSBorrowerID,
                            BCSModifiedBy
                       ) VALUES (?, ?)
                       """;
        
        String sql_3 = """
                       INSERT INTO borrower_audit_logs (
                            BAL_BCSSetID,
                            BALFieldChanged,
                            BALOldValue,
                            BALNewValue
                       ) VALUES (?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
            
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {

                    pstmt.setInt(1, borrowerID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Borrower not found.");
                        }
                        
                        oldValue = result.getString("borrowerAddress");
                    }

                }
                
                if (java.util.Objects.equals(oldValue, newBorrowerAddress_temp)) {
                
                    connection.rollback();
                    return;
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, borrowerID_temp);
                    pstmt.setString(1, newBorrowerAddress_temp);
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update borrower address.");
                    }
                }
                
                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setInt(1, borrowerID_temp);
                    pstmt.setString(2, (modifiedBy_temp == null || modifiedBy_temp.isBlank()) ? null : modifiedBy_temp);
                    pstmt.executeUpdate();
                    
                    try (ResultSet generatedKeys =  pstmt.getGeneratedKeys()) {
                    
                        if (!generatedKeys.next()) {
                        
                            throw new SQLException("Failed to generate change set ID.");
                        }
                        
                        generatedKey = generatedKeys.getInt(1);
                    }
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_3)) {
                
                    pstmt.setInt(1, generatedKey);
                    pstmt.setString(2, "borrower.borrowerAddress");
                    pstmt.setString(3, oldValue);
                    pstmt.setString(4, newBorrowerAddress_temp);
                    pstmt.executeUpdate();
                }
                
                connection.commit();
            } catch (SQLException | RuntimeException e) {
            
                try {
                
                    connection.rollback();
                    
                } catch (SQLException rollBackError) {
                
                    e.addSuppressed(rollBackError);
                }
                
                throw e;
            }
        }
    }
    
    public void updateBorrowerPhoneNo(int borrowerID_temp, String newBorrowerPhoneNo_temp, String modifiedBy_temp) throws SQLException {
        
        String sql_0 = """
                       SELECT borrowerPhoneNo
                       FROM borrowers
                       WHERE borrowerID = ?
                       FOR UPDATE
                       """;
        
        String sql_1 = """
                       UPDATE borrowers
                       SET borrowerPhoneNo = ?,
                           borrowerLatestUpdate  = CURRENT_TIMESTAMP
                       WHERE borrowerID = ?
                       """;
        
        String sql_2 = """
                       INSERT INTO borrower_change_sets (
                            BCSBorrowerID,
                            BCSModifiedBy
                       ) VALUES (?, ?)
                       """;
        
        String sql_3 = """
                       INSERT INTO borrower_audit_logs (
                            BAL_BCSSetID,
                            BALFieldChanged,
                            BALOldValue,
                            BALNewValue
                       ) VALUES (?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
            
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {

                    pstmt.setInt(1, borrowerID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Borrower not found.");
                        }
                        
                        oldValue = result.getString("borrowerPhoneNo");
                    }

                }
                
                if (java.util.Objects.equals(oldValue, newBorrowerPhoneNo_temp)) {
                
                    connection.rollback();
                    return;
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, borrowerID_temp);
                    pstmt.setString(1, newBorrowerPhoneNo_temp);
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update borrower phone no.");
                    }
                }
                
                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setInt(1, borrowerID_temp);
                    pstmt.setString(2, (modifiedBy_temp == null || modifiedBy_temp.isBlank()) ? null : modifiedBy_temp);
                    pstmt.executeUpdate();
                    
                    try (ResultSet generatedKeys =  pstmt.getGeneratedKeys()) {
                    
                        if (!generatedKeys.next()) {
                        
                            throw new SQLException("Failed to generate change set ID.");
                        }
                        
                        generatedKey = generatedKeys.getInt(1);
                    }
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_3)) {
                
                    pstmt.setInt(1, generatedKey);
                    pstmt.setString(2, "borrower.borrowerPhoneNo");
                    pstmt.setString(3, oldValue);
                    pstmt.setString(4, newBorrowerPhoneNo_temp);
                    pstmt.executeUpdate();
                }
                
                connection.commit();
            } catch (SQLException | RuntimeException e) {
            
                try {
                
                    connection.rollback();
                    
                } catch (SQLException rollBackError) {
                
                    e.addSuppressed(rollBackError);
                }
                
                throw e;
            }
        }
    }
    
    public void updateBorrowerEmailAddress(int borrowerID_temp, String newBorrowerEmailAddress_temp_parameter, String modifiedBy_temp) throws SQLException {
        
        String newBorrowerEmailAddress_temp = (newBorrowerEmailAddress_temp_parameter == null || newBorrowerEmailAddress_temp_parameter.isBlank()) ? null : newBorrowerEmailAddress_temp_parameter;
        
        String sql_0 = """
                       SELECT borrowerEmailAddress
                       FROM borrowers
                       WHERE borrowerID = ?
                       FOR UPDATE
                       """;
        
        String sql_1 = """
                       UPDATE borrowers
                       SET borrowerEmailAddress = ?,
                           borrowerLatestUpdate  = CURRENT_TIMESTAMP
                       WHERE borrowerID = ?
                       """;
        
        String sql_2 = """
                       INSERT INTO borrower_change_sets (
                            BCSBorrowerID,
                            BCSModifiedBy
                       ) VALUES (?, ?)
                       """;
        
        String sql_3 = """
                       INSERT INTO borrower_audit_logs (
                            BAL_BCSSetID,
                            BALFieldChanged,
                            BALOldValue,
                            BALNewValue
                       ) VALUES (?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
            
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {

                    pstmt.setInt(1, borrowerID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Borrower not found.");
                        }
                        
                        oldValue = result.getString("borrowerEmailAddress");
                    }

                }
                
                if (java.util.Objects.equals(oldValue, newBorrowerEmailAddress_temp)) {
                
                    connection.rollback();
                    return;
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, borrowerID_temp);
                    pstmt.setString(1, newBorrowerEmailAddress_temp);
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update borrower email address.");
                    }
                }
                
                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setInt(1, borrowerID_temp);
                    pstmt.setString(2, (modifiedBy_temp == null || modifiedBy_temp.isBlank()) ? null : modifiedBy_temp);
                    pstmt.executeUpdate();
                    
                    try (ResultSet generatedKeys =  pstmt.getGeneratedKeys()) {
                    
                        if (!generatedKeys.next()) {
                        
                            throw new SQLException("Failed to generate change set ID.");
                        }
                        
                        generatedKey = generatedKeys.getInt(1);
                    }
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_3)) {
                
                    pstmt.setInt(1, generatedKey);
                    pstmt.setString(2, "borrower.borrowerEmailAddress");
                    pstmt.setString(3, oldValue);
                    pstmt.setString(4, newBorrowerEmailAddress_temp);
                    pstmt.executeUpdate();
                }
                
                connection.commit();
            } catch (SQLException | RuntimeException e) {
            
                try {
                
                    connection.rollback();
                    
                } catch (SQLException rollBackError) {
                
                    e.addSuppressed(rollBackError);
                }
                
                throw e;
            }
        }
    }
    
    public void updateBorrowerStatus(int borrowerID_temp, String newBorrowerStatus_temp) throws SQLException {
        
        String sql_0 = """
                       SELECT borrowerStatus
                       FROM borrowers
                       WHERE borrowerID = ?
                       FOR UPDATE
                       """;
        
        String sql_1 = """
                       UPDATE borrowers
                       SET borrowerStatus = ?
                       WHERE borrowerID = ?
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
            
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {

                    pstmt.setInt(1, borrowerID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Borrower not found.");
                        }
                        
                        oldValue = result.getString("borrowerStatus");
                    }

                }
                
                if (java.util.Objects.equals(oldValue, newBorrowerStatus_temp)) {
                
                    connection.rollback();
                    return;
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, borrowerID_temp);
                    pstmt.setString(1, newBorrowerStatus_temp);
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update borrower status.");
                    }
                }
                
                connection.commit();
            } catch (SQLException | RuntimeException e) {
            
                try {
                
                    connection.rollback();
                    
                } catch (SQLException rollBackError) {
                
                    e.addSuppressed(rollBackError);
                }
                
                throw e;
            }
        }
        
    }
    
}
