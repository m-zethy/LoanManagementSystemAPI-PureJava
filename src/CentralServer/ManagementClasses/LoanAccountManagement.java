package CentralServer.ManagementClasses;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.BorrowerAccount;
import CentralServer.DomainClasses.LoanAccount;
import DatabaseConnection.BorrowerDataManagement;
import DatabaseConnection.LoanDataManagement;


// IMPORT JAVA LIBRARY ======================================================= //
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;



// MAIN CLASS ================================================================ //
public class LoanAccountManagement {

    
    // MAIN VARIABLES ======================================================== //
    private final BorrowerDataManagement borrowerDataManagement;
    private final BorrowerAccountManagement borrowerAccountManagement;
    private final LoanDataManagement loanDataManagement;
    private PaymentAccountManagement paymentAccountManagement;
    private LoanCalculator calculator;
    
    
    // CONSTRUCTOR =========================================================== //
    public LoanAccountManagement() {
        
        borrowerDataManagement = new BorrowerDataManagement();
        borrowerAccountManagement = new BorrowerAccountManagement();
        loanDataManagement = new LoanDataManagement();
    }
    
    
    // GETTER METHODS ======================================================== //
    public HashMap<Integer, LoanAccount> getAllLoans() throws SQLException {

        return loanDataManagement.getLoansDatabase();
    }
    
    public LoanAccount getLoan(int loanID_temp) throws SQLException {

        return loanDataManagement.getLoanAccount(loanID_temp);
    }
    
    public BigDecimal getLoanCurrentOutandingBalance(int loanID_temp) throws SQLException {
        
        paymentAccountManagement = new PaymentAccountManagement();
        
        BigDecimal futureValue = getLoanFutureValue(loanID_temp);
        BigDecimal paymentSum = paymentAccountManagement.getPaymentSum(loanID_temp);
        
            if (paymentSum == null) return futureValue;
        
        return futureValue.subtract(paymentSum);
    }
    
    public ArrayList<String> getLoanAllBorrowerIDAndNames() throws SQLException {
    
        ArrayList<String> listContainer = new ArrayList<>();
        HashMap<Integer, BorrowerAccount> loanContainer = borrowerDataManagement.getBorrowersDatabase();
        
        for (BorrowerAccount loan : loanContainer.values()) {
        
            if (loan == null) continue;
            
            String option = "B" + loan.getBorrowerID() + " - " + loan.getBorrowerName();
            listContainer.add(option);
        }
        
        return listContainer;
    }
    
    public List<Integer> getAllLoanID() throws SQLException {
    
        List<Integer> listContainer = new ArrayList<>();
        HashMap<Integer, LoanAccount> loanContainer = loanDataManagement.getLoansDatabase();
        
        for (LoanAccount loan : loanContainer.values()) {
        
            if (loan == null) continue;
            
            int option = loan.getLoanID();
            listContainer.add(option);
        }
        
        return listContainer;
    }
    
    public String getLoanStatus(int loanID) throws SQLException {

        LoanAccount loan = loanDataManagement.getLoanAccount(loanID);

        return loan.getLoanStatus();
    }

    public LocalDateTime getLoanDateOfCreation(int loanID) throws SQLException {

        LoanAccount loan = loanDataManagement.getLoanAccount(loanID);

        return loan.getLoanDateOfcreation();
    }

    public BigDecimal getLoanFutureValue(int loanID) throws SQLException {
        
        LoanAccount loan = loanDataManagement.getLoanAccount(loanID);
        
        String loanInterestType = loan.getLoanInterestType();
        BigDecimal loanPrincipalAmount = loan.getLoanPrincipalAmount();
        BigDecimal loanInterestRate = loan.getLoanInterestRate();
        BigDecimal loanNumberInYears = loan.getLoanNumberInYears();
        
        calculator = new LoanCalculator();
        
        BigDecimal loanFutureValue;
        if (loanInterestType.toLowerCase().contains("simple")) {
        
            loanFutureValue = calculator.calculateSimpleInterestFV(
                    loanPrincipalAmount, 
                    loanInterestRate, 
                    loanNumberInYears
            );
        } else if (loanInterestType.toLowerCase().contains("compound")) {
        
            loanFutureValue = calculator.calculateCompoundInterestFV(
                    loanPrincipalAmount, 
                    loanInterestRate, 
                    loanNumberInYears
            );
        } else throw new SQLException("Failed to retrieve proper interest type.");

        return loanFutureValue;
    }
    
    
    // CREATE & DELETE METHODS =============================================== //
    public int createLoan(
        int loanBorrowerID_temp,
        BigDecimal loanPrincipalAmount_temp,
        String loanInterestType_temp_parameter,
        BigDecimal loanInterestRate_temp_parameter,
        BigDecimal loanTimeNumber_temp,
        String loanTimeType_temp        
    ) throws SQLException {
               
        calculator = new LoanCalculator();
        
        BigDecimal loanNumberInYears_temp = null;        
        if (loanTimeType_temp.toLowerCase().trim().contains("week")) {
        
            loanNumberInYears_temp = (loanTimeNumber_temp.multiply(
                    new BigDecimal("365").divide(new BigDecimal("52"))
            )).divide(new BigDecimal("365"));
        } else if (loanTimeType_temp.toLowerCase().trim().contains("month")) {
        
            loanNumberInYears_temp = (loanTimeNumber_temp.multiply(
                    new BigDecimal("365").divide(new BigDecimal("12"))
            )).divide(new BigDecimal("365"));
        } else if (loanTimeType_temp.toLowerCase().trim().contains("year")) {
        
            loanNumberInYears_temp = loanTimeNumber_temp;
        } else throw new IllegalArgumentException("Invalid time unit.");
        
        BigDecimal loanInterestRate_temp = loanInterestRate_temp_parameter.divide(new BigDecimal("100"));
        
        loanBorrowerIDValidator(loanBorrowerID_temp);
        loanPrincipalAmountValidator(loanPrincipalAmount_temp);
        loanInterestTypeValidator(loanInterestType_temp_parameter);
        loanInterestRateValidator(loanInterestRate_temp);
        loanTimeNumberValidator(loanTimeNumber_temp);
        loanTimeTypeValidator(loanTimeType_temp);
        
        String loanInterestType_temp;
        if (loanInterestType_temp_parameter.toLowerCase().contains("simple")) {
        
            loanInterestType_temp = "SIMPLE";
        } else if (loanInterestType_temp_parameter.toLowerCase().contains("compound")) {
        
            loanInterestType_temp = "COMPOUND";
        } else throw new IllegalArgumentException("Interest type is not under option.");
        
        int loanID_temp = loanDataManagement.insertLoan(
                loanBorrowerID_temp, 
                loanPrincipalAmount_temp, 
                loanInterestType_temp, 
                loanInterestRate_temp, 
                loanNumberInYears_temp
        );
        
        borrowerAccountManagement.updateBorrowerStatus(loanBorrowerID_temp, "ACTIVE");
        return loanID_temp;
    }

    public void deleteLoan(int loanID_temp) throws SQLException {

        loanDataManagement.deleteLoan(loanID_temp);
    }

    
    // UPDATE METHODS ======================================================== //
    public void updateLoanStatus(int loanID_temp, String newLoanStatus) throws SQLException {
        
        loanDataManagement.updateLoanStatus(loanID_temp, newLoanStatus);
        
        loanStatusValidator(newLoanStatus);
    }
    
    public void setLoanStatus(int loanID_temp, String newLoanStatus) throws SQLException {
    
        loanDataManagement.updateLoanStatus(loanID_temp, newLoanStatus);
    }
    
    public void updateLoanOutstandingBalance(int loanID_temp) throws SQLException {
    
        BigDecimal newLoanOutstandingBalance = getLoanCurrentOutandingBalance(loanID_temp);
    }
    
    
    // VALIDATOR (HELPER) METHODS ============================================ //
    private void loanBorrowerIDValidator(int loanBorrowerID_temp) throws SQLException {
    
        if (loanBorrowerID_temp < 100001 && loanBorrowerID_temp > 199999) {
        
            throw new IllegalArgumentException("Invalid loan id.");
        }
        
        if (!borrowerAccountManagement.getAllBorrowerID().contains(loanBorrowerID_temp)) {
        
            throw new IllegalArgumentException("Borrower ID does not exists.");
        }
    }
    
    private void loanPrincipalAmountValidator(BigDecimal loanPrincipalAmount_temp) {
    
        if (loanPrincipalAmount_temp.compareTo(BigDecimal.ZERO) <= 0) {
        
            throw new IllegalArgumentException("Amount inputted must be greater than zero.");
        }
    }
    
    private void loanInterestTypeValidator(String loanInterestType_temp) {
    
        if (loanInterestType_temp == null || loanInterestType_temp.isBlank()) {
        
            throw new IllegalArgumentException("Interest type cannot be blank.");
        }
        
        if (!loanInterestType_temp.toLowerCase().contains("simple") && !loanInterestType_temp.toLowerCase().contains("compound")) {
        
            throw new IllegalArgumentException("Chosen interest type is invalid.");
        }
    }
    
    private void loanInterestRateValidator(BigDecimal loanInterestRate_temp) {
    
        if (loanInterestRate_temp.compareTo(BigDecimal.ZERO) <= 0) {
        
            throw new IllegalArgumentException("Interest rate must be greater than zero.");
        }
    }
    
    private void loanTimeNumberValidator(BigDecimal loanInterestRate_temp) {
    
        if (loanInterestRate_temp.compareTo(BigDecimal.ZERO) <= 0) {
        
            throw new IllegalArgumentException("Number of time must be greater than zero.");
        }
    }
    
    private void loanTimeTypeValidator(String loanTimeType_temp) {
    
        if (loanTimeType_temp == null || loanTimeType_temp.isBlank()) {
        
            throw new IllegalArgumentException("Interest type cannot be blank.");
        }
        
        if (!loanTimeType_temp.toLowerCase().contains("year") && 
                !loanTimeType_temp.toLowerCase().contains("month") && 
                !loanTimeType_temp.toLowerCase().contains("week")
        ) {
        
            throw new IllegalArgumentException("Chosen time unit is invalid.");
        }
    }
    
    private void loanStatusValidator(String loanStatus_temp) {
    
        if (!java.util.Set.of(
                "ACTIVE",
                "INACTIVE",
                "FULLY PAID"
        ).contains(loanStatus_temp)) {
        
            throw new IllegalArgumentException("Invalid loan account status.");
        }
    }
    
    public String getObjectProperty(int loanID_temp, int propertyNumber) throws SQLException {
        
        String variableValue = null;
        
        LoanAccount loan = getLoan(loanID_temp);
        
        switch (propertyNumber) {
            
            case 1:
                int loanID = loan.getLoanID();
                if (loanID != 0) variableValue = "\"loanID\": " + String.valueOf(loanID);
                break;
                
            case 2:
                int loanBorrowerID = loan.getLoanBorrowerID();
                if (loanBorrowerID != 0) variableValue = "\"loanBorrowerID\": \"" + loanBorrowerID + "\"";
                break;
            
            case 3:
                BigDecimal loanPrincipalAmount = loan.getLoanPrincipalAmount();
                if (loanPrincipalAmount != null) variableValue = "\"loanPrincipalAmount\": \"" + String.valueOf(loanPrincipalAmount) + "\"";
                break;
            
            case 4:
                String loanInterestType = loan.getLoanInterestType();
                if (loanInterestType != null && !loanInterestType.isBlank()) variableValue = "\"loanInterestType\": \"" + loanInterestType + "\"";
                break;
            
            case 5:
                BigDecimal loanInterestRate = loan.getLoanInterestRate();
                if (loanInterestRate != null) variableValue = "\"loanInterestRate\": \"" + String.valueOf(loanInterestRate) + "\"";
                break;
            
            case 6:
                BigDecimal loanNumberInYears = loan.getLoanNumberInYears();
                if (loanNumberInYears != null) variableValue = "\"loanNumberInYears\": \"" + String.valueOf(loanNumberInYears) + "\"";
                break;
            
            case 7:
                LocalDateTime loanDateOfCreation = loan.getLoanDateOfcreation();
                if (loanDateOfCreation != null) variableValue = "\"loanDateOfCreation\": \"" + String.valueOf(loanDateOfCreation) + "\"";
                break;
            
            case 8:
                String loanStatus = loan.getLoanStatus();
                if (loanStatus != null && !loanStatus.isBlank()) variableValue = "\"loanStatus\": \"" + loanStatus + "\"";
                break;
            
            case 9:
                LocalDateTime loanLatestUpdate = loan.getLoanLatestUpdate();
                if (loanLatestUpdate != null) variableValue = "\"loanLatestUpdate\": \"" + String.valueOf(loanLatestUpdate) + "\"";
                break;
            
            case 10:
                BigDecimal loanFutureValue = loan.getLoanFutureValue();
                if (loanFutureValue != null) variableValue = "\"loanFutureValue\": \"" + String.valueOf(loanFutureValue) + "\"";
                
            case 11:
                BigDecimal loanAccumalatedInterest = loan.getLoanAccumulatedInterest();
                if (loanAccumalatedInterest != null) variableValue = "\"loanAccumalatedInterest\": \"" + String.valueOf(loanAccumalatedInterest) + "\"";
                
            default:
                break;
        }
        
        return variableValue;
    }
    
}
