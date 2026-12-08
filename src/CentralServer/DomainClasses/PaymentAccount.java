package CentralServer.DomainClasses;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentAccount {

    private static final long serialVersionUID = 1L;

    private int paymentID;
    private String paymentTitle;
    private int paymentLoanID;
    private int paymentBorrowerID;
    private BigDecimal paymentAmount;
    private LocalDateTime paymentDateOfCreation;
    private String paymentMethod;

    public PaymentAccount(
        int paymentID_temp,
        String paymentTitle_temp,
        int paymentLoanID_temp,
        int paymentBorrowerID_temp,
        BigDecimal paymentAmount_temp,
        LocalDateTime paymentDateOfCreation_temp,
        String paymentMethod_temp
    ) {
        paymentID = paymentID_temp;
        paymentTitle = paymentTitle_temp;
        paymentLoanID = paymentLoanID_temp;
        paymentBorrowerID = paymentBorrowerID_temp;
        paymentAmount = paymentAmount_temp;
        paymentDateOfCreation = paymentDateOfCreation_temp;
        paymentMethod = paymentMethod_temp;
    }

    public int getPaymentID() {
        return paymentID;
    }

    public String getPaymentTitle() {
        return paymentTitle;
    }

    public int getPaymentLoanID() {
        return paymentLoanID;
    }

    public int getPaymentBorrowerID() {
        return paymentBorrowerID;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public LocalDateTime getPaymentDateOfCreation() {
        return paymentDateOfCreation;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public String getParentForeignKeyFieldName() {
    
        return "paymentLoanID";
    }
}