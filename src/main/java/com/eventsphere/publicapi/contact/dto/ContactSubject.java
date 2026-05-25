package com.eventsphere.publicapi.contact.dto;

/**
 * Dropdown options for the "Contact Us" form subject field.
 */
public enum ContactSubject {
    GENERAL_INQUIRY("General Inquiry"),
    TECHNICAL_SUPPORT("Technical Support"),
    PARTNERSHIP("Partnership"),
    BUG_REPORT("Bug Report"),
    FEEDBACK("Feedback"),
    OTHER("Other");

    private final String displayName;

    ContactSubject(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
