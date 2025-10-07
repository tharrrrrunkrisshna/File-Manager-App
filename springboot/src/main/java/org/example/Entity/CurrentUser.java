package org.example.Entity;

public class CurrentUser {
    private int CurrUserId;
    private String CurrName;
    private String CurrEmail;

    public int getCurrUserId() {
        return CurrUserId;
    }

    public void setCurrUserId(int currUserId) {
        CurrUserId = currUserId;
    }

    public String getCurrName() {
        return CurrName;
    }

    public void setCurrName(String currName) {
        CurrName = currName;
    }

    public String getCurrEmail() {
        return CurrEmail;
    }

    public void setCurrEmail(String currEmail) {
        CurrEmail = currEmail;
    }
}
