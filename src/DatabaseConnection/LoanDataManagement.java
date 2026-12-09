package DatabaseConnection;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.LoanAccount;


// IMPORT JAVA LIBRARY (SQL) ================================================= //
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Timestamp;


// IMPORT JAVA LIBRARY ======================================================= //
import java.util.HashMap;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;


// MAIN CLASS ================================================================ //
public class LoanDataManagement implements AccountDataManagementInterface<LoanAccount> {
    
    // MAIN VARIABLES ======================================================== //
    HashMap<Integer, LoanAccount> loanContainer;
    LoanAccount loan;
    
    // CONSTRUCTOR =========================================================== //
    public LoanDataManagement() {}
    
    // GETTER METHODS ======================================================== //
    @Override
    public HashMap<Integer, LoanAccount> getDatabase() throws SQLException {
        
        loanContainer = new HashMap<>();
        
        String sql = """
                     SELECT *
                     FROM loans
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet result = pstmt.executeQuery()
        ) {
        
            while (result.next()) {
            
                int loanID = result.getInt("loanID");
                int loanBorrowerID = result.getInt("loanBorrowerID");
                BigDecimal loanPrincipalAmount = result.getBigDecimal("loanPrincipalAmount");
                String loanInterestType = result.getString("loanInterestType");
                BigDecimal loanInterestRate = result.getBigDecimal("loanInterestRate");
                BigDecimal loanNumberInYears = result.getBigDecimal("loanNumberInYears");
                
                Timestamp sqlLoanDateOfCreation = result.getTimestamp("loanDateOfCreation");
                LocalDateTime loanDateOfCreation = (sqlLoanDateOfCreation != null) ? sqlLoanDateOfCreation.toLocalDateTime() : null;
                
                String loanStatus = result.getString("loanStatus");
                
                Timestamp sqlLoanDateOfUpdate = result.getTimestamp("loanLatestUpdate");
                LocalDateTime loanDateOfUpdate = sqlLoanDateOfUpdate.toLocalDateTime();
                
                LoanAccount loan = new LoanAccount(
                        loanID,
                        loanBorrowerID,
                        loanPrincipalAmount,
                        loanInterestType,
                        loanInterestRate,
                        loanNumberInYears,
                        loanDateOfCreation,
                        loanStatus,
                        loanDateOfUpdate
                );
                
                loanContainer.put(loanID, loan);
            }
            
            return loanContainer;    
        }
    }
    
    @Override
    public LoanAccount getAccount(int loanID_temp) throws SQLException {
            
        String sql = """
                     SELECT *
                     FROM loans
                     WHERE loanID = ?
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
        ) {
            
            pstmt.setInt(1, loanID_temp);
            
            try (ResultSet result = pstmt.executeQuery()) {
            
                if (!result.next()) {
            
                    throw new SQLException("Loan account not found.");
                }

                int loanID = result.getInt("loanID");
                int loanBorrowerID = result.getInt("loanBorrowerID");
                BigDecimal loanPrincipalAmount = result.getBigDecimal("loanPrincipalAmount");
                String loanInterestType = result.getString("loanInterestType");
                BigDecimal loanInterestRate = result.getBigDecimal("loanInterestRate");
                BigDecimal loanNumberInYears = result.getBigDecimal("loanNumberInYears");

                Timestamp sqlLoanDateOfCreation = result.getTimestamp("loanDateOfCreation");
                LocalDateTime loanDateOfCreation = (sqlLoanDateOfCreation != null) ? sqlLoanDateOfCreation.toLocalDateTime() : null;

                String loanStatus = result.getString("loanStatus");

                Timestamp sqlLoanDateOfUpdate = result.getTimestamp("loanLatestUpdate");
                LocalDateTime loanDateOfUpdate = sqlLoanDateOfUpdate.toLocalDateTime();

                loan = new LoanAccount(
                        loanID,
                        loanBorrowerID,
                        loanPrincipalAmount,
                        loanInterestType,
                        loanInterestRate,
                        loanNumberInYears,
                        loanDateOfCreation,
                        loanStatus,
                        loanDateOfUpdate
                );

                return loan;
            }
        }
    }
    
    @Override
    public ArrayList<LoanAccount> getAccounts(ArrayList<Integer> loanIDs_temp) throws SQLException {
    
        ArrayList<LoanAccount> loanContainer = new ArrayList<>();
        
        String placeholder = String.join(", ", Collections.nCopies(loanIDs_temp.size(), "?"));
        
        String sql = """
                     SELECT *
                     FROM loans
                     WHERE loanID IN (%s)
                     """.formatted(placeholder);
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)
        ) {
            
            for (int i = 0; i < loanIDs_temp.size(); i++) {
            
                pstmt.setInt(i + 1, loanIDs_temp.get(i));
            }
            
            try (ResultSet result = pstmt.executeQuery()) {

                while (result.next()) {
                
                    int loanID = result.getInt("loanID");
                    int loanBorrowerID = result.getInt("loanBorrowerID");
                    BigDecimal loanPrincipalAmount = result.getBigDecimal("loanPrincipalAmount");
                    String loanInterestType = result.getString("loanInterestType");
                    BigDecimal loanInterestRate = result.getBigDecimal("loanInterestRate");
                    BigDecimal loanNumberInYears = result.getBigDecimal("loanNumberInYears");

                    Timestamp sqlLoanDateOfCreation = result.getTimestamp("loanDateOfCreation");
                    LocalDateTime loanDateOfCreation = (sqlLoanDateOfCreation != null) ? sqlLoanDateOfCreation.toLocalDateTime() : null;

                    String loanStatus = result.getString("loanStatus");

                    Timestamp sqlLoanDateOfUpdate = result.getTimestamp("loanLatestUpdate");
                    LocalDateTime loanDateOfUpdate = sqlLoanDateOfUpdate.toLocalDateTime();

                    LoanAccount loan = new LoanAccount(
                            loanID,
                            loanBorrowerID,
                            loanPrincipalAmount,
                            loanInterestType,
                            loanInterestRate,
                            loanNumberInYears,
                            loanDateOfCreation,
                            loanStatus,
                            loanDateOfUpdate
                    );
                    
                    loanContainer.add(loan);
                }
            }
        }
        
        return loanContainer.isEmpty() ? null : loanContainer;
    }
    
    @Override
    public ArrayList<Integer> getAccountIDs(String resourceParentForeignKeyFieldName, ArrayList<Integer> resourceParentIDs) throws SQLException {
    
        ArrayList<Integer> loanIDs = null;
        
        if (resourceParentIDs == null || resourceParentForeignKeyFieldName == null) {
        
            loanIDs = getAllLoanIDs();
        } else {
        
            loanIDs = getLoanIDsWithParentIDs(resourceParentForeignKeyFieldName, resourceParentIDs);
        }
        
        return loanIDs;
    }
    
    private ArrayList<Integer> getAllLoanIDs() throws SQLException {
        
        ArrayList<Integer> loanIDs = new ArrayList<>();
        
        String sql = """
                     SELECT loanID
                     FROM loans
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet result = pstmt.executeQuery()
        ) {
        
            while (result.next()) {
                    
                loanIDs.add(result.getInt("loanID"));
            }
        }
        
        return loanIDs.isEmpty() ? null : loanIDs;
    }
    
    private ArrayList<Integer> getLoanIDsWithParentIDs(String parentForeignKey, ArrayList<Integer> resourceParentIDs) throws SQLException {
    
        ArrayList<Integer> loanIDs = new ArrayList<>();
        
        String placeholder = String.join(", ", Collections.nCopies(resourceParentIDs.size(), "?"));
        
        String sql = """
                     SELECT loanID
                     FROM loans
                     WHERE %s IN (%s)
                     """.formatted(parentForeignKey, placeholder);
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
        
            for (int i = 0; i < resourceParentIDs.size(); i++) {
            
                pstmt.setInt(i + 1, resourceParentIDs.get(i));
            }

            try (ResultSet result = pstmt.executeQuery()) {

                while(result.next()) {

                    loanIDs.add(result.getInt("loanID"));
                }
            }
            
        }
        
        return loanIDs.isEmpty() ? null : loanIDs;
    }
    
    
    // INSERT & DELETE METHODS  ============================================== //
    public int insertLoan(
            int loanBorrowerID_temp,
            BigDecimal loanPrincipalAmount_temp,
            String loanInterestType_temp,
            BigDecimal loanInterestRate_temp,
            BigDecimal loanNumberInYears_temp
    ) throws SQLException {
        
        String sql_0 = """
                       INSERT INTO loans (
                            loanBorrowerID,
                            loanPrincipalAmount,
                            loanInterestType,
                            loanInterestRate,
                            loanNumberInYears
                       ) VALUES (?, ?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
                
                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setInt(1, loanBorrowerID_temp);
                    pstmt.setBigDecimal(2, loanPrincipalAmount_temp);
                    pstmt.setString(3, loanInterestType_temp);
                    pstmt.setBigDecimal(4, loanInterestRate_temp);
                    pstmt.setBigDecimal(5, loanNumberInYears_temp);
                    pstmt.executeUpdate();
                    
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    
                        if (!generatedKeys.next()) {
                        
                            throw new SQLException("Failed to generate unique key ID.");
                        }
                        
                        generatedKey = generatedKeys.getInt(1);
                    }
                }
                
                connection.commit();
                return generatedKey;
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
    
    public void deleteLoan(int loanID_temp) throws SQLException {
    
        String sql = """
                     DELETE FROM loans
                     WHERE loan = ?
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)
        ) {
        
            pstmt.setInt(1, loanID_temp);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
            
                throw new SQLException("Loan account not found to be deleted.");
            }
        }
    }
    
    
    // UPDATE METHODS ======================================================== //
    public void updateLoanFieldValue(String loanField_temp, int loanID_temp, String newloanFieldValue_temp, String modifiedBy_temp) throws SQLException {
    
        if (!java.util.Set.of(
                "loanBorrowerID",
                "loanPrincipalAmount",
                "loanInterestType",
                "loanInterestRate",
                "loanNumberInYears"
        ).contains(loanField_temp)) {
        
            throw new IllegalArgumentException("Invalid loan account field.");
        }
        
        String sql_0 = "SELECT " + loanField_temp +
                       """
                       FROM loans
                       WHERE loanID = ?
                       FOR UPDATE
                       """;

        String sql_1 = "UPDATE loans SET " + loanField_temp + 
                       """
                           = ?,
                           loanLatestUpdate = CURRENT_TIMESTAMP
                       WHERE loanID = ?
                       """;

        String sql_2 = """
                       INSERT INTO loan_change_sets (
                           LCSLoanID,
                           LCSModifiedBy
                       ) VALUES (?, ?)
                       """;

        String sql_3 = """
                       INSERT INTO loan_audit_logs (
                           LAL_LCSSetID,
                           LALFieldChanged,
                           LALOldValue,
                           LALNewValue
                       ) VALUES (?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
                
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {
                
                    pstmt.setInt(1, loanID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Loan account not found.");
                        }
                        
                        oldValue = result.getString(loanField_temp);
                    }
                }
                
                if (loanField_temp.equalsIgnoreCase("loanBorrowerID")) {
                
                    if (Integer.parseInt(oldValue) == Integer.parseInt(newloanFieldValue_temp)) {
                
                        connection.rollback();
                        return;
                    }
                } else if (loanField_temp.equalsIgnoreCase("loanInterestType") || loanField_temp.equalsIgnoreCase("loanStatus")) {
                
                    if (java.util.Objects.equals(oldValue, newloanFieldValue_temp)) {
                
                        connection.rollback();
                        return;
                    }
                } else {
                
                    if (new BigDecimal(oldValue).compareTo(new BigDecimal(newloanFieldValue_temp)) == 0) {
                
                        connection.rollback();
                        return;
                    }
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, loanID_temp);
                    
                    if (loanField_temp.equalsIgnoreCase("loanBorrowerID")) pstmt.setInt(1, Integer.parseInt(newloanFieldValue_temp));
                    else if (loanField_temp.equalsIgnoreCase("loanInterestType") || loanField_temp.equalsIgnoreCase("loanStatus")) pstmt.setString(1, newloanFieldValue_temp);
                    else pstmt.setBigDecimal(1, new BigDecimal(newloanFieldValue_temp));
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update " + loanField_temp + ".");
                    }
                }
                
                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setInt(1, loanID_temp);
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
                    pstmt.setString(2, "loan." + loanField_temp);
                    pstmt.setString(3, oldValue);
                    pstmt.setString(4, newloanFieldValue_temp);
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
    
    public void updateLoanStatus(int loanID_temp, String newLoanStatus_temp) throws SQLException {
        
        String sql_0 = """
                       SELECT loanStatus
                       FROM loans
                       WHERE loanID = ?
                       FOR UPDATE
                       """;
        
        String sql_1 = """
                       UPDATE loans
                       SET loanStatus = ?
                       WHERE loanID = ?
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
            
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {

                    pstmt.setInt(1, loanID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Loan account not found.");
                        }
                        
                        oldValue = result.getString("loanStatus");
                    }

                }
                
                if (java.util.Objects.equals(oldValue, newLoanStatus_temp)) {
                
                    connection.rollback();
                    return;
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, loanID_temp);
                    pstmt.setString(1, newLoanStatus_temp);
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update loan account status.");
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
