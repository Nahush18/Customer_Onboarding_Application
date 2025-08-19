package com.bank.kyc.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class EmailTemplateBuilder {

    public String buildWelcomeCustomer(String name, String customerId) {
        return "Dear " + name + ",\n\n" +
               "Welcome to UNS Bank! We are pleased to have you with us.\n\n" +
               "Your Customer ID is: " + customerId + "\n\n" +
               "To complete your onboarding process, please upload your KYC (Know Your Customer) documents at your earliest convenience.\n" +
               "This helps us ensure compliance and provide you with uninterrupted banking services.\n\n" +
               "If you have any questions, our customer support team is ready to assist you.\n\n" +
               "Warm regards,\n" +
               "Compliance Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildKycNotification(String name, List<String> verifiedDocs, List<String> rejectedDocs, Map<String, String> rejectionReasons) {
        StringBuilder builder = new StringBuilder();
        builder.append("Dear ").append(name).append(",\n\n")
               .append("Thank you for submitting your KYC documents.\n\n")
               .append("Here is the status update of your submitted documents:\n\n");

        for (String doc : verifiedDocs) {
            builder.append("✅ ").append(doc).append(" - Verified successfully\n");
        }
        if (!rejectedDocs.isEmpty()) {
            builder.append("\nDocuments that require your attention:\n");
            for (String doc : rejectedDocs) {
                builder.append("❌ ").append(doc).append(" - Rejected due to: ")
                       .append(rejectionReasons.getOrDefault(doc, "Reason not specified")).append("\n");
            }
            builder.append("\nKindly re-upload the rejected documents at your earliest convenience to avoid any disruption in services.\n");
        } else {
            builder.append("\nAll your documents have been verified successfully. Thank you for your prompt submission.\n");
        }

        builder.append("\nShould you need any help, please reach out to our support team.\n\n")
               .append("Best regards,\n")
               .append("Compliance Team\n")
               .append("UNS Bank\n")
               .append("Email: nkthuse123@gmail.com\n");

        return builder.toString();
    }

    public String buildAccountCreated(String name, String accountNumber, String type) {
        return "Dear " + name + ",\n\n" +
               "Congratulations! Your account with UNS Bank has been successfully created.\n\n" +
               "Account Details:\n" +
               "----------------------------------\n" +
               "Account Number : " + accountNumber + "\n" +
               "Account Type   : " + type + "\n" +
               "----------------------------------\n\n" +
               "You can now enjoy full access to your account and our banking services.\n\n" +
               "Thank you for trusting UNS Bank.\n\n" +
               "Sincerely,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildAdminRegistration(String username) {
        return "Hello " + username + ",\n\n" +
               "You have been successfully registered as an administrator for UNS Bank's customer management system.\n\n" +
               "Please use your credentials to log in and begin managing customer accounts.\n\n" +
               "For any support, contact IT support.\n\n" +
               "Best regards,\n" +
               "Security Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildKycSuccessMail(String name, String customerId) {
        return "Dear " + name + ",\n\n" +
               "Congratulations! We are happy to inform you that all your KYC documents have been successfully verified.\n\n" +
               "Your Customer ID: " + customerId + "\n\n" +
               "You are now fully KYC compliant with UNS Bank and can enjoy unrestricted access to all banking services.\n\n" +
               "Thank you for your cooperation.\n\n" +
               "Warm regards,\n" +
               "Compliance Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }
}
