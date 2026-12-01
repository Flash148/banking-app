package com.bank.util;
import java.util.Set;

public final class NoteTags {

    private NoteTags() {
        // Prevent instances of this class.
    }

    public static final String GENERAL = "general";
    public static final String CUSTOMER_REQUEST = "customer-request";
    public static final String WIRE_TRANSFER = "wire-transfer";
    public static final String SUSPICIOUS_ACTIVITY = "suspicious-activity";
    public static final String RESOLVED = "resolved";
    public static final String COMPLAINT = "complaint";
    public static final String FRAUD_CONCERN = "fraud-concern";
    public static final String EMPLOYEE_ACTION = "employee-action";
    public static final String ACCOUNT_UPDATE = "account-update";

    public static final Set<String> ALLOWED_TAGS = Set.of(
        GENERAL,
        CUSTOMER_REQUEST,
        WIRE_TRANSFER,
        SUSPICIOUS_ACTIVITY,
        RESOLVED,
        COMPLAINT,
        FRAUD_CONCERN,
        EMPLOYEE_ACTION,
        ACCOUNT_UPDATE
    );

    public static boolean isAllowed(String tag) {
        return tag != null &&
            ALLOWED_TAGS.contains(
                tag.trim().toLowerCase(java.util.Locale.ROOT)
            );
    }
}
