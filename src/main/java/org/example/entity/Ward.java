package org.example.entity;

public class Ward {

    private int wardId;
    private String wardName;

    public Ward() {
    }

    public Ward(int wardId, String wardName) {
        setWardId(wardId);
        setWardName(wardName);
    }

    public int getWardId() {
        return wardId;
    }

    public void setWardId(int wardId) {
        if (wardId <= 0) {
            throw new IllegalArgumentException("Ward ID must be positive");
        }
        this.wardId = wardId;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        if (wardName == null || wardName.trim().isEmpty()) {
            throw new IllegalArgumentException("Ward name cannot be empty");
        }
        this.wardName = wardName;
    }

    @Override
    public String toString() {
        return "Ward ID: " + wardId +
                ", Ward Name: " + wardName;
    }
}


