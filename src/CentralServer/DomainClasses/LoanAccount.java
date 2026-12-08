package CentralServer.DomainClasses;

import CentralServer.ManagementClasses.LoanCalculator;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class LoanAccount {

    private static final long serialVersionUID = 1L;

    // Input Variables
    private int loanID = 0;
    private int loanBorrowerID = 0;
    private BigDecimal loanPrincipalAmount = null;
    private String loanInterestType = null;
    private BigDecimal loanInterestRate = null;
    private BigDecimal loanNumberInYears = null;
    private LocalDateTime loanDateOfCreation = null;
    private String loanStatus = null;
    private LocalDateTime loanLatestUpdate = null;

    // Output Variables
    private BigDecimal loanFutureValue = null;
    private BigDecimal loanAccumalatedInterest = null;

    public LoanAccount(
        int loanID_temp,
        int loanBorrowerID_temp,
        BigDecimal loanPrincipalAmount_temp,
        String loanInterestType_temp,
        BigDecimal loanInterestRate_temp,
        BigDecimal loanNumberInYears_temp,
        LocalDateTime loanDateOfStart_temp,
        String loanLoanStatus_temp,
        LocalDateTime loanDateOfUpdate_temp
    ) {

        // Store input values
        loanID = loanID_temp;
        loanBorrowerID = loanBorrowerID_temp;
        loanPrincipalAmount = loanPrincipalAmount_temp;
        loanInterestType = loanInterestType_temp;
        loanInterestRate = loanInterestRate_temp;
        loanNumberInYears = loanNumberInYears_temp;
        loanDateOfCreation = loanDateOfStart_temp;
        loanStatus = loanLoanStatus_temp;
        loanLatestUpdate = loanDateOfUpdate_temp;
        
        
        LoanCalculator calculator = new LoanCalculator();

        if (loanInterestType_temp.toLowerCase().contains("simple")) {

            loanFutureValue = calculator.calculateSimpleInterestFV(loanPrincipalAmount_temp, loanInterestRate_temp, loanNumberInYears_temp);
            loanAccumalatedInterest = calculator.calculateSimpleInterest(loanPrincipalAmount_temp, loanInterestRate_temp, loanNumberInYears_temp);
        } else if (loanInterestType_temp.toLowerCase().contains("compound")) {

            loanFutureValue = calculator.calculateCompoundInterestFV(loanPrincipalAmount_temp, loanInterestRate_temp, loanNumberInYears_temp);
            loanAccumalatedInterest = calculator.calculateCompoundInterest(loanPrincipalAmount_temp, loanInterestRate_temp, loanNumberInYears_temp);
        } else {

            loanFutureValue = null;
            loanAccumalatedInterest = null;
        }
    }

    // Loan Account ID
    public int getLoanID() {
        return loanID;
    }

    // Borrower ID
    public int getLoanBorrowerID() {
        return loanBorrowerID;
    }

    // Principal Amount
    public BigDecimal getLoanPrincipalAmount() {
        return loanPrincipalAmount;
    }

    // Interest Type
    public String getLoanInterestType() {
        return loanInterestType;
    }

    // Interest Rate
    public BigDecimal getLoanInterestRate() {
        return loanInterestRate;
    }

    // Time Number
    public BigDecimal getLoanNumberInYears() {
        return loanNumberInYears;
    }

    // Date of Start
    public LocalDateTime getLoanDateOfcreation() {
        return loanDateOfCreation;
    }

    // Loan Status
    public String getLoanStatus() {
        return loanStatus;
    }
    
    // Future Value
    public BigDecimal getLoanFutureValue() {
        return loanFutureValue;
    }

    // Interest
    public BigDecimal getLoanAccumulatedInterest() {
        return loanAccumalatedInterest;
    }
    
    public LocalDateTime getLoanLatestUpdate() {
    
        return loanLatestUpdate;
    }
    
    public String getParentForeignKeyFieldName() {
    
        return "loanBorrowerID";
    }

}
