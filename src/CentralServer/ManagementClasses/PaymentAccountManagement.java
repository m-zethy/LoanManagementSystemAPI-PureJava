package CentralServer.ManagementClasses;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.LoanAccount;
import CentralServer.DomainClasses.PaymentAccount;
import DatabaseConnection.PaymentDataManagement;


// IMPORT JAVA LIBRARY ======================================================= //
import java.sql.SQLException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;


// MAIN CLASS ================================================================ //
public class PaymentAccountManagement {
    
    // MAIN VARIABLES ======================================================== //
    private final PaymentDataManagement paymentDataManagement;
    private final LoanAccountManagement loanAccountManagement;
    
    
    // CONSTRUCTOR =========================================================== //
    public PaymentAccountManagement() {

        paymentDataManagement = new PaymentDataManagement();
        loanAccountManagement = new LoanAccountManagement();
    }
    
    
    // GETTER METHODS ======================================================== //
    public LocalDateTime getPaymentDateOfCreation(int paymentID) throws SQLException {

        PaymentAccount payment = paymentDataManagement.getPayment(paymentID);

        return payment.getPaymentDateOfCreation();
    }
    
    public HashMap<Integer, PaymentAccount> getAllPayments() throws SQLException {

        return paymentDataManagement.getPaymentsDatabase();
    }
    
    public ArrayList<PaymentAccount> getAllPaymentsOrdered() throws SQLException {
        
        ArrayList<PaymentAccount> list = new ArrayList<>();
        HashMap<Integer, PaymentAccount> allPayments = getAllPayments();
        
        for (PaymentAccount payment : allPayments.values()) {
        
            if (payment == null) continue;
            
            list.add(payment);
        }
        
        return list;
    }
    
    public BigDecimal getPaymentSum(int paymentLoanID_temp) throws SQLException {
    
        return paymentDataManagement.getPaymentSum(paymentLoanID_temp);
    }
    
    public PaymentAccount getPayment(int paymentID_temp) throws SQLException {

        return paymentDataManagement.getPayment(paymentID_temp);
    }
    
        public ArrayList<String> getPaymentAllLoanIDAndBorrowerID() throws SQLException {
    
        ArrayList<String> listContainer = new ArrayList<>();
        HashMap<Integer, LoanAccount> loanContainer = loanAccountManagement.getAllLoans();
        
        for (LoanAccount loan : loanContainer.values()) {
        
            if (loan == null) continue;
            
            String option = "L" + loan.getLoanID()+ " - B" + loan.getLoanBorrowerID();
            listContainer.add(option);
        }
        
        return listContainer;
    }
    
    
    // CREATE & DELETE METHODS =============================================== //
    public int createPayment(
        String paymentTitle_temp,
        int paymentLoanID_temp,
        BigDecimal paymentAmount_temp,
        String paymentMethod_temp
    ) throws SQLException {
        
        paymentTitleValidator(paymentTitle_temp);
        paymentLoanIDValidator(paymentLoanID_temp);
        paymentAmountValidator(paymentAmount_temp);
        paymentMethodValidator(paymentMethod_temp);
        
        int paymentID_temp = paymentDataManagement.insertPayment(
                paymentTitle_temp,
                paymentLoanID_temp,
                paymentAmount_temp,
                paymentMethod_temp
        );
        
        loanAccountManagement.updateLoanOutstandingBalance(paymentLoanID_temp);
        
        if (loanAccountManagement.getLoanCurrentOutandingBalance(paymentLoanID_temp).compareTo(new BigDecimal(BigInteger.ZERO)) <= 0) {
        
            loanAccountManagement.updateLoanStatus(paymentLoanID_temp, "FULLY PAID");
        } else {
        
            loanAccountManagement.updateLoanStatus(paymentLoanID_temp, "ACTIVE");
        }
        
        return paymentID_temp;
    }

    public void deletePaymentAccount(int paymentID_temp) throws SQLException {

        paymentDataManagement.deletePayment(paymentID_temp);
    }
    
    
    // VALIDATOR METHODS ==================================================== //
    private void paymentTitleValidator(String paymentTitle_temp) {
    
        if (paymentTitle_temp == null || paymentTitle_temp.isBlank()) {
        
            throw new IllegalArgumentException("Payment title cannot be empty.");
        }
    }
    
    private void paymentLoanIDValidator(int paymentLoanID_temp) throws SQLException {
    
        if (paymentLoanID_temp < 200001 && paymentLoanID_temp > 299999) {
        
            throw new IllegalArgumentException("Invalid loan account ID.");
        }
        
        if (!loanAccountManagement.getAllLoanID().contains(paymentLoanID_temp)) {
        
            throw new IllegalArgumentException("Loan ID doesn't exists.");
        }
    }
    
    private void paymentAmountValidator(BigDecimal paymentAmount_temp) {
    
        if (paymentAmount_temp.compareTo(BigDecimal.ZERO) <= 0) {
        
            throw new IllegalArgumentException("Amount inputted must be greater than zero.");
        }
    }
    
    private void paymentMethodValidator(String paymentMethod_temp) {
    
        if (paymentMethod_temp == null || paymentMethod_temp.isBlank()) {
        
            throw new IllegalArgumentException("Interest type cannot be blank.");
        }
        
        if (!paymentMethod_temp.toLowerCase().contains("cash") && 
                !paymentMethod_temp.toLowerCase().contains("bank") && 
                !paymentMethod_temp.toLowerCase().contains("check")
        ) {
        
            throw new IllegalArgumentException("Chosen payment method is invalid.");
        }
    }
    
    public String getObjectProperty(int paymentID_temp, int propertyNumber) throws SQLException {
        
        String variableValue = null;
        
        PaymentAccount payment = getPayment(paymentID_temp);
        
        switch (propertyNumber) {
            
            case 1:
                int paymentID = payment.getPaymentID();
                if (paymentID != 0) variableValue = "\"paymentID\": " + String.valueOf(paymentID);
                break;
                
            case 2:
                String paymentTitle = payment.getPaymentTitle();
                if (paymentTitle != null && !paymentTitle.isBlank()) variableValue = "\"paymentTitle\": \"" + paymentTitle + "\"";
                break;
            
            case 3:
                int paymentLoanID = payment.getPaymentLoanID();
                if (paymentLoanID != 0) variableValue = "\"paymentLoanID\": " + String.valueOf(paymentLoanID);
                break;
            
            case 4:
                int paymentBorrowerID = payment.getPaymentBorrowerID();
                if (paymentBorrowerID != 0) variableValue = "\"paymentBorrowerID\": " + String.valueOf(paymentBorrowerID);
                break;
            
            case 5:
                BigDecimal paymentAmount = payment.getPaymentAmount();
                if (paymentAmount != null) variableValue = "\"paymentAmount\": \"" + String.valueOf(paymentAmount) + "\"";
                break;
            
            case 6:
                LocalDateTime paymentDateOfCreation = payment.getPaymentDateOfCreation();
                if (paymentDateOfCreation != null) variableValue = "\"paymentDateOfCreation\": \"" + String.valueOf(paymentDateOfCreation) + "\"";
                break;
            
            case 7:
                String paymentMethod = payment.getPaymentMethod();
                if (paymentMethod != null && !paymentMethod.isBlank()) variableValue = "\"paymentMethod\": \"" + paymentMethod + "\"";
                break;
                
            default:
                break;
        }
        
        return variableValue;
    }
    
}
