package com.bank.account.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class EmailTemplateBuilder {

    public String buildAccountCreated(String name, String accountNumber, String accountType) {
        return "Dear " + name + ",\n\n" +
               "Welcome to UNS Bank! We are delighted to inform you that your new account has been successfully opened.\n\n" +
               "Here are your account details for your reference:\n" +
               "----------------------------------------\n" +
               "Account Number : " + accountNumber + "\n" +
               "Account Type   : " + accountType + "\n" +
               "----------------------------------------\n\n" +
               "With your UNS Bank account, you gain access to a wide range of banking products and services tailored to meet your financial goals.\n" +
               "We encourage you to explore our online and mobile banking platforms for seamless access anytime, anywhere.\n\n" +
               "If you have any questions or need assistance, our dedicated customer support team is here to help.\n\n" +
               "Thank you for choosing UNS Bank. We look forward to being your trusted financial partner.\n\n" +
               "Warm regards,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildAccountActivated(String name, String accountNumber) {
        return "Dear " + name + ",\n\n" +
               "Good news! Your UNS Bank account (Account Number: " + accountNumber + ") has been successfully activated and is now ready for you to use.\n\n" +
               "You can start enjoying the benefits of your account immediately, including deposits, withdrawals, transfers, and online banking services.\n\n" +
               "For your security, we recommend setting up two-factor authentication and regularly monitoring your account activities.\n\n" +
               "If you require any assistance or have questions, please don’t hesitate to reach out to our customer care team.\n\n" +
               "Thank you for banking with UNS Bank. We are committed to providing you with excellent service and financial solutions.\n\n" +
               "Best regards,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildAccountDeactivated(String name, String accountNumber, String reason) {
        return "Dear " + name + ",\n\n" +
               "We regret to inform you that your UNS Bank account (Account Number: " + accountNumber + ") has been deactivated effective immediately.\n\n" +
               "Reason for deactivation:\n" +
               reason + "\n\n" +
               "Please note that this action may affect your ability to perform transactions or access certain banking services.\n\n" +
               "If you believe this was done in error, or if you need further clarification, please contact our customer support team as soon as possible.\n\n" +
               "We value you as a customer and hope to resolve any issues swiftly.\n\n" +
               "Thank you for your attention.\n\n" +
               "Sincerely,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }

    public String buildAccountStatusChanged(String name, String accountNumber, String newStatus) {
        return "Dear " + name + ",\n\n" +
               "We would like to inform you that the status of your UNS Bank account (Account Number: " + accountNumber + ") has been updated.\n\n" +
               "New Account Status: " + newStatus + "\n\n" +
               "This update reflects changes in your account's standing and may affect your access to certain services.\n\n" +
               "For any questions or assistance regarding this status change, please reach out to our customer service team.\n\n" +
               "We appreciate your continued trust in UNS Bank and remain committed to providing you with exceptional banking experiences.\n\n" +
               "Warm regards,\n" +
               "Customer Service Team\n" +
               "UNS Bank\n" +
               "Email: nkthuse123@gmail.com\n";
    }
}
