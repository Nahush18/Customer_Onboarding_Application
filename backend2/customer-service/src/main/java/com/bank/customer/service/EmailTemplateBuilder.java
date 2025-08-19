package com.bank.customer.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;


@Component
public class EmailTemplateBuilder {

    public String buildWelcomeCustomer(String name, String customerId) {
        return "Dear " + name + ",\n\n" +
               "Welcome to UNS Bank! We are thrilled to have you with us.\n\n" +
               "Your Customer ID is: " + customerId + "\n\n" +
               "To complete your registration, please upload your KYC (Know Your Customer) documents at your earliest convenience.\n" +
               "This will help us serve you better and comply with regulatory requirements.\n\n" +
               "If you need any assistance, our customer support team is ready to help.\n\n" +
               "Warm regards,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildKycNotification(String name, List<String> verifiedDocs, List<String> rejectedDocs, Map<String, String> rejectionReasons) {
        StringBuilder builder = new StringBuilder();
        builder.append("Dear ").append(name).append(",\n\n")
               .append("Thank you for submitting your KYC documents.\n\n")
               .append("Here is the current status of your documents:\n\n");

        for (String doc : verifiedDocs) {
            builder.append("✅ ").append(doc).append(" - Verified successfully\n");
        }
        if (!rejectedDocs.isEmpty()) {
            builder.append("\nDocuments requiring re-submission:\n");
            for (String doc : rejectedDocs) {
                builder.append("❌ ").append(doc).append(" - Rejected due to: ").append(rejectionReasons.getOrDefault(doc, "Reason not specified")).append("\n");
            }
            builder.append("\nPlease re-upload the rejected documents at your earliest convenience to avoid delays in account processing.\n");
        } else {
            builder.append("\nAll your documents have been verified successfully. Thank you for your prompt response.\n");
        }

        builder.append("\nIf you have any questions or need support, please contact our customer care team.\n\n")
               .append("Best regards,\n")
               .append("Customer Service Team\n")
               .append("UNS Bank\n")
               .append("Email: nkthuse123@gmail.com\n");

        return builder.toString();
    }

    public String buildAccountCreated(String name, String accountNumber, String type) {
        return "Dear " + name + ",\n\n" +
               "Congratulations! Your new account has been successfully created with UNS Bank.\n\n" +
               "Account Details:\n" +
               "----------------------------------\n" +
               "Account Number : " + accountNumber + "\n" +
               "Account Type   : " + type + "\n" +
               "----------------------------------\n\n" +
               "You can now enjoy our full range of banking services tailored to your needs.\n\n" +
               "For easy access, consider registering for our online banking platform.\n\n" +
               "Thank you for choosing UNS Bank. We look forward to serving you.\n\n" +
               "Sincerely,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildAdminRegistration(String username) {
        return "Hello " + username + ",\n\n" +
               "You have been successfully registered as an administrator for UNS Bank's customer management system.\n\n" +
               "Please log in using your credentials to start managing customer accounts and services.\n\n" +
               "If you encounter any issues logging in or need further assistance, please contact the IT support team.\n\n" +
               "Best regards,\n" +
               "Security Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }
}


