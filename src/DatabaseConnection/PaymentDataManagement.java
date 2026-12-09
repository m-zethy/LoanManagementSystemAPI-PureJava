package DatabaseConnection;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.PaymentAccount;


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
public class PaymentDataManagement implements AccountDataManagementInterface<PaymentAccount> {
    
    // MAIN VARIABLES ======================================================== //
    private HashMap<Integer, PaymentAccount> paymentContainer;
    private PaymentAccount payment;
    
    
    // CONSTRUCTOR =========================================================== //
    public PaymentDataManagement() {}
    
    
    // GETTER METHODS ======================================================== //
    @Override
    public HashMap<Integer, PaymentAccount> getDatabase() throws SQLException {
        
        paymentContainer = new HashMap<>();
        
        String sql = """
                     SELECT
                        p.paymentID,
                        p.paymentTitle,
                        p.paymentLoanAccountID,
                        l.loanAccountBorrowerID,
                        p.paymentAmount,
                        p.paymentDateOfCreation,
                        p.paymentMethod
                     FROM payments AS p
                     LEFT JOIN loanAccounts AS l
                        ON p.paymentLoanAccountID = l.loanAccountID
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet result = pstmt.executeQuery()
        ) {
        
            while (result.next()) {
            
                int paymentID = result.getInt("paymentID");
                String paymentTitle = result.getString("paymentTitle");
                int paymentLoanAccountID = result.getInt("paymentLoanAccountID");
                int paymentBorrowerID = result.getInt("loanAccountBorrowerID");
                BigDecimal paymentAmount = result.getBigDecimal("paymentAmount");
                
                Timestamp sqlPaymentDateOfCreation = result.getTimestamp("paymentDateOfCreation");
                LocalDateTime paymentDateOfCreation = (sqlPaymentDateOfCreation != null) ? sqlPaymentDateOfCreation.toLocalDateTime() : null;
                
                String paymentMethod = result.getString("paymentMethod");
                
                PaymentAccount payment = new PaymentAccount(
                        paymentID,
                        paymentTitle,
                        paymentLoanAccountID,
                        paymentBorrowerID,
                        paymentAmount,
                        paymentDateOfCreation,
                        paymentMethod
                );
                
                paymentContainer.put(paymentID, payment);
            }
            
            return paymentContainer;    
        }
    }
    
    @Override
    public PaymentAccount getAccount(int paymentID_temp) throws SQLException {
            
        String sql = """
                     SELECT
                        p.paymentID,
                        p.paymentTitle,
                        p.paymentLoanAccountID,
                        l.loanAccountBorrowerID,
                        p.paymentAmount,
                        p.paymentDateOfCreation,
                        p.paymentMethod
                     FROM payments AS p
                     LEFT JOIN loanAccounts AS l
                        ON p.paymentLoanAccountID = l.loanAccountID
                     WHERE paymentID = ?
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
        ) {
            
            pstmt.setInt(1, paymentID_temp);
            
            try (ResultSet result = pstmt.executeQuery()) {
            
                if (!result.next()) {
            
                    throw new SQLException("Payment not found.");
                }

                int paymentID = result.getInt("paymentID");
                String paymentTitle = result.getString("paymentTitle");
                int paymentLoanAccountID = result.getInt("paymentLoanAccountID");
                int paymentBorrowerID = result.getInt("loanAccountBorrowerID");
                BigDecimal paymentAmount = result.getBigDecimal("paymentAmount");

                Timestamp sqlPaymentDateOfCreation = result.getTimestamp("paymentDateOfCreation");
                LocalDateTime paymentDateOfCreation = (sqlPaymentDateOfCreation != null) ? sqlPaymentDateOfCreation.toLocalDateTime() : null;

                String paymentMethod = result.getString("paymentMethod");

                payment = new PaymentAccount(
                        paymentID,
                        paymentTitle,
                        paymentLoanAccountID,
                        paymentBorrowerID,
                        paymentAmount,
                        paymentDateOfCreation,
                        paymentMethod
                );

                return payment;
            }
        }
    }
    
    @Override
    public ArrayList<PaymentAccount> getAccounts(ArrayList<Integer> paymentIDs_temp) throws SQLException {
    
        ArrayList<PaymentAccount> paymentContainer = new ArrayList<>();
        
        String placeholder = String.join(", ", Collections.nCopies(paymentIDs_temp.size(), "?"));
        
        String sql = """
                     SELECT *
                     FROM payments
                     WHERE paymentID IN (%s)
                     """.formatted(placeholder);
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)
        ) {
            
            for (int i = 0; i < paymentIDs_temp.size(); i++) {
            
                pstmt.setInt(i + 1, paymentIDs_temp.get(i));
            }
            
            try (ResultSet result = pstmt.executeQuery()) {

                while (result.next()) {
                
                    int paymentID = result.getInt("paymentID");
                    String paymentTitle = result.getString("paymentTitle");
                    int paymentLoanAccountID = result.getInt("paymentLoanAccountID");
                    int paymentBorrowerID = result.getInt("loanAccountBorrowerID");
                    BigDecimal paymentAmount = result.getBigDecimal("paymentAmount");

                    Timestamp sqlPaymentDateOfCreation = result.getTimestamp("paymentDateOfCreation");
                    LocalDateTime paymentDateOfCreation = (sqlPaymentDateOfCreation != null) ? sqlPaymentDateOfCreation.toLocalDateTime() : null;

                    String paymentMethod = result.getString("paymentMethod");

                    PaymentAccount payment = new PaymentAccount(
                            paymentID,
                            paymentTitle,
                            paymentLoanAccountID,
                            paymentBorrowerID,
                            paymentAmount,
                            paymentDateOfCreation,
                            paymentMethod
                    );
                    
                    paymentContainer.add(payment);
                }
            }
        }
        
        return paymentContainer.isEmpty() ? null : paymentContainer;
    }
   
    public BigDecimal getPaymentSum(int paymentLoanAccountID_temp) throws SQLException {
    
        String sql = """
                     SELECT SUM(paymentAmount) AS paymentSum
                     FROM payments
                     WHERE paymentLoanAccountID = ?
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            
            BigDecimal paymentSum;
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            
                pstmt.setInt(1, paymentLoanAccountID_temp);
                
                try (ResultSet result = pstmt.executeQuery()) {
                
                    if (!result.next()) {
                    
                        throw new SQLException("");
                    }
                    
                    paymentSum = result.getBigDecimal("paymentSum");
                }
                
                connection.commit();
                return paymentSum;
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
    
    @Override
    public ArrayList<Integer> getAccountIDs(String resourceParentForeignKeyFieldName, ArrayList<Integer> resourceParentIDs) throws SQLException {
    
        ArrayList<Integer> paymentIDs = null;
        
        if (resourceParentIDs == null || resourceParentForeignKeyFieldName == null) {
        
            paymentIDs = getAllPaymentIDs();
        } else {
        
            paymentIDs = getPaymentIDsWithParentIDs(resourceParentForeignKeyFieldName, resourceParentIDs);
        }
        
        return paymentIDs;
    }
    
    private ArrayList<Integer> getAllPaymentIDs() throws SQLException {
        
        ArrayList<Integer> paymentIDs = new ArrayList<>();
        
        String sql = """
                     SELECT paymentID
                     FROM payments
                     """;
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet result = pstmt.executeQuery()
        ) {
        
            while (result.next()) {
                    
                paymentIDs.add(result.getInt("paymentID"));
            }
        }
        
        return paymentIDs.isEmpty() ? null : paymentIDs;
    }
    
    private ArrayList<Integer> getPaymentIDsWithParentIDs(String parentForeignKey, ArrayList<Integer> resourceParentIDs) throws SQLException {
    
        ArrayList<Integer> paymentIDs = new ArrayList<>();
        
        String placeholder = String.join(", ", Collections.nCopies(resourceParentIDs.size(), "?"));
        
        String sql = """
                     SELECT paymentID
                     FROM payments
                     WHERE %s IN (%s)
                     """.formatted(parentForeignKey, placeholder);
        
        try (Connection connection = MainDatabaseConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
        
            for (int i = 0; i < resourceParentIDs.size(); i++) {
            
                pstmt.setInt(i + 1, resourceParentIDs.get(i));
            }

            try (ResultSet result = pstmt.executeQuery()) {

                while(result.next()) {

                    paymentIDs.add(result.getInt("paymentID"));
                }
            }
            
        }
        
        return paymentIDs.isEmpty() ? null : paymentIDs;
    }
    
    
    // INSERY & DELETE METHODS =============================================== //
    public int insertPayment(
            String paymentTitle_temp,
            int paymentLoanAccountID_temp,
            BigDecimal paymentAmount_temp,
            String paymentMethod_temp
            ) throws SQLException {
        
        String sql_0 = """
                       INSERT INTO payments (
                            paymentTitle,
                            paymentLoanAccountID,
                            paymentAmount,
                            paymentMethod
                       ) VALUES (?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
                
                int paymentGeneratedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setString(1, paymentTitle_temp);
                    pstmt.setInt(2, paymentLoanAccountID_temp);
                    pstmt.setBigDecimal(3, paymentAmount_temp);
                    pstmt.setString(4, paymentMethod_temp);
                    pstmt.executeUpdate();           
                    
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    
                        if (!generatedKeys.next()) {
                        
                            throw new SQLException("Failed to generate key ID.");
                        }
                        
                        paymentGeneratedKey = generatedKeys.getInt(1);
                    }
                }
                
                connection.commit();
                return paymentGeneratedKey;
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
    
    public boolean deletePayment(int paymentID_temp) throws SQLException {
    
        String sql_0 = """
                       SELECT paymentAmount, paymentLoanAccountID
                       FROM payments
                       WHERE paymentID = ?
                       """;
        
        String sql_1 = """
                       SELECT loanAccountOutstandingBalance
                       FROM loanAccounts
                       WHERE loanAccountID = ?
                       """;
        
        String sql_2 = """
                       DELETE FROM payments
                       WHERE paymentID = ?
                       """;
        
        String sql_3 = """
                       UPDATE loanAccounts
                       SET loanAccountOutstandingBalance = ?
                       WHERE loanAccountID = ?
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
            
                BigDecimal amount;
                int loanAccountID;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {
                
                    pstmt.setInt(1, paymentID_temp);
                                        
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Payment is not found.");
                        }
                        
                        amount = result.getBigDecimal("paymentAmount");
                        loanAccountID = result.getInt("paymentLoanAccountID");
                    }
                }
                
                BigDecimal previousOutstandingBalance;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(1, loanAccountID);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Loan account is not found.");
                        }
                        
                        previousOutstandingBalance = result.getBigDecimal("loanAccountOutstandingBalance");
                    }
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2)) {
                
                    pstmt.setInt(1, paymentID_temp);
                    int rowsAffected = pstmt.executeUpdate();
                    
                    if (rowsAffected == 0) {
                    
                        throw  new SQLException("Payment not found to be deleted.");
                    }
                }
                
                BigDecimal newOutstandingBalance = previousOutstandingBalance.subtract(amount);
                try (PreparedStatement pstmt = connection.prepareStatement(sql_3)) {
                
                    pstmt.setBigDecimal(1, newOutstandingBalance);
                    pstmt.setInt(2, loanAccountID);
                    int rowsAffected = pstmt.executeUpdate();
                    
                    if (rowsAffected == 0) {
                    
                        throw  new SQLException("Loan account not found to be changed.");
                    }
                }
                
                connection.commit();
                return true;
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
    
    
    // UPDATE METHODS ======================================================== //
    public void updatePaymentFieldValue(String paymentField_temp, int paymentID_temp, String newPaymentFieldValue_temp, String modifiedBy_temp) throws SQLException {
    
        if (!java.util.Set.of(
                "paymentTitle",
                "paymentLoanAccountID",
                "paymentAmount",
                "paymentMethod"
        ).contains(paymentField_temp)) {
        
            throw new IllegalArgumentException("Invalid payment field.");
        }
        
        String sql_0 = "SELECT " + paymentField_temp +
                       """
                       FROM payments
                       WHERE paymentID = ?
                       FOR UPDATE
                       """;

        String sql_1 = "UPDATE payments SET " + paymentField_temp + 
                       """
                           = ?,
                           paymentLatestUpdate = CURRENT_TIMESTAMP
                       WHERE paymentID = ?
                       """;

        String sql_2 = """
                       INSERT INTO payment_change_sets (
                           PCSPaymentID,
                           PCSModifiedBy
                       ) VALUES (?, ?)
                       """;

        String sql_3 = """
                       INSERT INTO payment_audit_logs (
                           PAL_PCSSetID,
                           PALFieldChanged,
                           PALOldValue,
                           PALNewValue
                       ) VALUES (?, ?, ?, ?)
                       """;
        
        try (Connection connection = MainDatabaseConnection.getConnection()) {
        
            connection.setAutoCommit(false);
            
            try {
                
                String oldValue;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_0)) {
                
                    pstmt.setInt(1, paymentID_temp);
                    
                    try (ResultSet result = pstmt.executeQuery()) {
                    
                        if (!result.next()) {
                        
                            throw new SQLException("Payment not found.");
                        }
                        
                        oldValue = result.getString(paymentField_temp);
                    }
                }
                
                if (paymentField_temp.equalsIgnoreCase("loanAccountBorrowerID")) {
                
                    if (Integer.parseInt(oldValue) == Integer.parseInt(newPaymentFieldValue_temp)) {
                
                        connection.rollback();
                        return;
                    }
                } else if (paymentField_temp.equalsIgnoreCase("loanAccountInterestType") || paymentField_temp.equalsIgnoreCase("loanAccountStatus")) {
                
                    if (java.util.Objects.equals(oldValue, newPaymentFieldValue_temp)) {
                
                        connection.rollback();
                        return;
                    }
                } else {
                
                    if (new BigDecimal(oldValue).compareTo(new BigDecimal(newPaymentFieldValue_temp)) == 0) {
                
                        connection.rollback();
                        return;
                    }
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql_1)) {
                
                    pstmt.setInt(2, paymentID_temp);
                    
                    if (paymentField_temp.equalsIgnoreCase("loanAccountBorrowerID")) pstmt.setInt(1, Integer.parseInt(newPaymentFieldValue_temp));
                    else if (paymentField_temp.equalsIgnoreCase("loanAccountInterestType") || paymentField_temp.equalsIgnoreCase("loanAccountStatus")) pstmt.setString(1, newPaymentFieldValue_temp);
                    else pstmt.setBigDecimal(1, new BigDecimal(newPaymentFieldValue_temp));
                    
                    int rowsAffected = pstmt.executeUpdate();
                
                    if (rowsAffected == 0) {
                    
                        throw new SQLException("Failed to update " + paymentField_temp + ".");
                    }
                }
                
                int generatedKey;
                try (PreparedStatement pstmt = connection.prepareStatement(sql_2, Statement.RETURN_GENERATED_KEYS)) {
                
                    pstmt.setInt(1, paymentID_temp);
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
                    pstmt.setString(2, "payment." + paymentField_temp);
                    pstmt.setString(3, oldValue);
                    pstmt.setString(4, newPaymentFieldValue_temp);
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
    
}
