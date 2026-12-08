package CentralServer.ManagementClasses;


// IMPORT PACKAGES =========================================================== //
import CentralServer.DomainClasses.BorrowerAccount;
import DatabaseConnection.BorrowerDataManagement;


// IMPORT JAVA LIBRARY ======================================================= //
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


// MAIN CLASS ================================================================ //
public class BorrowerAccountManagement {
    
    // MAIN VARIABLES ======================================================== //
    private static BorrowerDataManagement borrowerDataManagement;
    
    
    // CONSTRUCTOR =========================================================== //
    public BorrowerAccountManagement() {
        
        borrowerDataManagement = new BorrowerDataManagement();
    }
    
    
    // GETTERS METHOD ======================================================== //
    public HashMap<Integer, BorrowerAccount> getAllBorrowers() throws SQLException {
        
        return borrowerDataManagement.getBorrowersDatabase();
    }
    
    public List<Integer> getAllBorrowerID() throws SQLException {
    
        List<Integer> listContainer = new ArrayList<>();
        HashMap<Integer, BorrowerAccount> borrowerContainer = borrowerDataManagement.getBorrowersDatabase();
        
        for (BorrowerAccount borrower : borrowerContainer.values()) {
        
            if (borrower == null) continue;
            
            int option = borrower.getBorrowerID();
            listContainer.add(option);
        }
        
        return listContainer;
    }
    
    public BorrowerAccount getBorrower(int borrowerID_temp) throws SQLException {
        
        return borrowerDataManagement.getBorrower(borrowerID_temp);
    }
    
    public String getBorrowerName(int borrowerID) throws SQLException {
        
        BorrowerAccount borrower = borrowerDataManagement.getBorrower(borrowerID);
        
        return borrower.getBorrowerName();
    }
    
    public LocalDate getBorrowerAge(int borrowerID) throws SQLException {
        
        BorrowerAccount borrower = borrowerDataManagement.getBorrower(borrowerID);
        
        return borrower.getBorrowerBirthday();
    }
    
    public char getBorrowerGender(int borrowerID) throws SQLException {
        
        BorrowerAccount borrower = borrowerDataManagement.getBorrower(borrowerID);
        
        return borrower.getBorrowerGender();
    }
    
    public String getBorrowerStatus(int borrowerID) throws SQLException {
        
        BorrowerAccount borrower = borrowerDataManagement.getBorrower(borrowerID);
        
        return borrower.getBorrowerStatus();
    }
    
    
    // CREATE & DELETE METHOD ================================================ //
    public int createBorrowerAccount( 
        String borrowerName_temp, 
        LocalDate borrowerBirthday_temp, 
        char borrowerGender_temp, 
        String borrowerAddress_temp, 
        String borrowerPhoneNo_temp,
        String borrowerEmailAddress_temp
    ) throws SQLException {
        
        borrowerNameValidator(borrowerName_temp);
        borrowerBirthdayValidator(borrowerBirthday_temp);
        borrowerGenderValidator(borrowerGender_temp);
        borrowerPhoneNoValidator(borrowerPhoneNo_temp);
        borrowerEmaiAddressValidator(borrowerEmailAddress_temp);
        
        int borrowerID_temp = borrowerDataManagement.insertBorrower(
                borrowerName_temp,
                borrowerBirthday_temp, 
                borrowerGender_temp, 
                borrowerAddress_temp, 
                borrowerPhoneNo_temp, 
                borrowerEmailAddress_temp
        );

        return borrowerID_temp;
    }
    
    public void deleteBorrowerAccount(int borrowerID_temp) throws SQLException {
        
        borrowerDataManagement.deleteBorrower(borrowerID_temp);
    }
    
    
    // UPDATE METHODS ======================================================== //
    public void updateBorrowerStatus(int borrowerID_temp, String newBorrowerStatus) throws SQLException {
        
        borrowerDataManagement.updateBorrowerStatus(borrowerID_temp, newBorrowerStatus);
        
        borrowerStatusValidator(newBorrowerStatus);
    }
    
    
    // VALIDATORS METHOD ===================================================== //
    private void borrowerNameValidator(String borrowerName_temp) {
    
        if (borrowerName_temp == null || borrowerName_temp.isBlank()) {
        
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
    }
    
    private void borrowerBirthdayValidator(LocalDate borrowerBirthday_temp) {
    
        if (ChronoUnit.YEARS.between(borrowerBirthday_temp, LocalDate.now()) < 18) {
        
            throw new IllegalArgumentException("Borrower under 18 cannot create their own account.");
        }
    }
    
    private void borrowerGenderValidator(char borrowerGender_temp) {
    
        if (borrowerGender_temp != 'M' && borrowerGender_temp != 'm' &&
            borrowerGender_temp != 'F' && borrowerGender_temp != 'f' &&
            borrowerGender_temp != ' ' && borrowerGender_temp != '\0'
        ) {
        
            throw  new IllegalArgumentException("Invalid borrower gender input.");
        }
    }
    
    private void borrowerPhoneNoValidator(String borrowerPhoneNo_temp) {

        if (borrowerPhoneNo_temp == null || borrowerPhoneNo_temp.isBlank()) {
        
            throw new IllegalArgumentException("Borrower phone number cannot be empty.");
        }
        
        if (!borrowerPhoneNo_temp.trim().matches("[0-9+()\\-\\s]+")) {
        
            throw new IllegalArgumentException("Phone number contains invalid characters.");
        }
        
        String digitsOnly = borrowerPhoneNo_temp.trim().replaceAll("\\D", "");
        
        if (digitsOnly.length() < 7 || digitsOnly.length() > 15) {
        
            throw new IllegalArgumentException("Phone number must contain 7 to 15 digits.");
        }
    }
    
    private void borrowerEmaiAddressValidator(String borrowerEmailAddress_temp) {
    
        if (!borrowerEmailAddress_temp.isBlank()) {
        
            if (!borrowerEmailAddress_temp.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            
                throw new IllegalArgumentException("Please enter a valid email address.");
            }
        }
    }
    
    private void borrowerStatusValidator(String borrowerStatus_temp) {
    
        if (!java.util.Set.of(
                "ACTIVE",
                "INACTIVE"
        ).contains(borrowerStatus_temp)) {
        
            throw new IllegalArgumentException("Invalid borrower status.");
        }
    }
    
    public String getObjectProperty(int borrowerID_temp, int propertyNumber) throws SQLException {
        
        String variableValue = null;
        
        BorrowerAccount borrower = getBorrower(borrowerID_temp);
        
        switch (propertyNumber) {
            
            case 1:
                int borrowerID = borrower.getBorrowerID();
                if (borrowerID != 0) variableValue = "\"borrowerID\": " + String.valueOf(borrowerID);
                break;
                
            case 2:
                String borrowerName = borrower.getBorrowerName();
                if (borrowerName != null && !borrowerName.isBlank()) variableValue = "\"borrowerName\": \"" + borrowerName + "\"";
                break;
            
            case 3:
                LocalDate borrowerBirthday = borrower.getBorrowerBirthday();
                if (borrowerBirthday != null) variableValue = "\"borrowerBirthday\": \"" + String.valueOf(borrowerBirthday) + "\"";
                break;
            
            case 4:
                char borrowerGender = borrower.getBorrowerGender();
                if (borrowerGender != '\u0000') variableValue = "\"borrowerGender\": \"" + String.valueOf(borrowerGender) + "\"";
                break;
            
            case 5:
                String borrowerAddress = borrower.getBorrowerAddress();
                if (borrowerAddress != null && !borrowerAddress.isBlank()) variableValue = "\"borrowerAddress\": \"" + borrowerAddress + "\"";
                break;
            
            case 6:
                String borrowerPhoneNo = borrower.getBorrowerAddress();
                if (borrowerPhoneNo != null && !borrowerPhoneNo.isBlank()) variableValue = "\"borrowerPhoneNo\": \"" + borrowerPhoneNo + "\"";
                break;
            
            case 7:
                String borrowerEmailAddress = borrower.getBorrowerEmailAddress();
                if (borrowerEmailAddress != null && !borrowerEmailAddress.isBlank()) variableValue = "\"borrowerEmailAddress\": \"" + borrowerEmailAddress + "\"";
                break;
            
            case 8:
                String borrowerStatus = borrower.getBorrowerStatus();
                if (borrowerStatus != null && !borrowerStatus.isBlank()) variableValue = "\"borrowerStatus\": \"" + borrowerStatus + "\"";
                break;
            
            case 9:
                LocalDateTime borrowerDateOfCreation = borrower.getBorrowerDateOfCreation();
                if (borrowerDateOfCreation != null) variableValue = "\"borrowerDateOfCreation\": \"" + String.valueOf(borrowerDateOfCreation) + "\"";
                break;
            
            case 10:
                LocalDateTime borrowerLatestUpdate = borrower.getBorrowerLatestUpdate();
                if (borrowerLatestUpdate != null) variableValue = "\"borrowerLatestUpdate\": \"" + String.valueOf(borrowerLatestUpdate) + "\"";
                break;
            
            default:
                break;
        }
        
        return variableValue;
    }
    
}
