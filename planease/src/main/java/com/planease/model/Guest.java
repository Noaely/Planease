package com.planease.model;

public class Guest {
    private String guestName, guestEmail, guestPhoneNum;
    private RSVPStatus guestStatus;
    private boolean actuallyAttended;

    public Guest(String guestName, String guestEmail, String guestPhoneNum, RSVPStatus guestStatus) {
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.guestPhoneNum = guestPhoneNum;
        this.guestStatus = guestStatus;
    }

    public void markAsAttended() { this.actuallyAttended = true; }
    public void updateContact(String email, String phone) {
        this.guestEmail = email;
        this.guestPhoneNum = phone;
    }
    
    public void setGuestStatus(RSVPStatus newStatus) {
        this.guestStatus = newStatus;
    }


    public String getGuestName() { return guestName; }
    public String getGuestPhoneNum() { return guestPhoneNum; }
    public RSVPStatus getGuestStatus() { return guestStatus; }
    public boolean hasActuallyAttended() { return actuallyAttended; }
    public String getGuestEmail() { return guestEmail; }

    
    @Override
    public String toString() {
        return String.format("Guest: %s | Phone: %s | RSVP: %s | Attended: %s",
            guestName, guestPhoneNum, guestStatus, actuallyAttended ? "Yes" : "No");
    }
}
