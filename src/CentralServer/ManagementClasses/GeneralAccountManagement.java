package CentralServer.ManagementClasses;

import CentralServer.Route.ResourceRelationship;
import CentralServer.DomainClasses.*;
import DatabaseConnection.BorrowerDataManagement;
import DatabaseConnection.LoanDataManagement;
import DatabaseConnection.PaymentDataManagement;

import java.sql.SQLException;
import java.util.ArrayList;

public class GeneralAccountManagement {
    
    private ResourceRelationship resourceRelationship;
    private BorrowerDataManagement borrowerDataManagement;
    private LoanDataManagement loanDataManagement;
    private PaymentDataManagement paymentDataManagement;
    
    public GeneralAccountManagement(ResourceRelationship resourceRelationship) {
    
        this.resourceRelationship = resourceRelationship;
        borrowerDataManagement = new BorrowerDataManagement();
        loanDataManagement = new LoanDataManagement();
        paymentDataManagement = new PaymentDataManagement();
    }
    
    public ArrayList<Integer> getAccountIDs(String resourceName, ArrayList<Integer> resourceParentIDs) throws SQLException, IllegalArgumentException {
        
        ArrayList<Integer> accountIDs;
        
        switch (resourceName) {
        
            case "borrowers":
                accountIDs = borrowerDataManagement.getBorrowerIDs(null, resourceParentIDs);
                break;
                
            case "loans":
                String loanParentForeignKeyFieldName = resourceRelationship.getRelationshipObject("loans").getParentForeignKeyFieldName();
                accountIDs = loanDataManagement.getLoanIDs(loanParentForeignKeyFieldName, resourceParentIDs);
                break;
                
            case "payments":
                String paymentParentForeignKeyFieldName = resourceRelationship.getRelationshipObject("payments").getParentForeignKeyFieldName();
                accountIDs = paymentDataManagement.getPaymentIDs(paymentParentForeignKeyFieldName, resourceParentIDs);
                break;
                
            default:
                throw new IllegalArgumentException("Unrcognized resource name.");
        }
        
        return accountIDs;
    }
    
    public ArrayList<BorrowerAccount> getBorrowerAccounts(ArrayList<Integer> borrowerIDs) throws SQLException {
        
        return borrowerDataManagement.getBorrowers(borrowerIDs);
    }
    
    public ArrayList<LoanAccount> getLoanAccounts(ArrayList<Integer> loanIDs) throws SQLException {
        
        return loanDataManagement.getLoans(loanIDs);
    }
    
    public ArrayList<PaymentAccount> getPaymentAccounts(ArrayList<Integer> paymentIDs) throws SQLException {
        
        return paymentDataManagement.getPayments(   paymentIDs);
    }
    
}