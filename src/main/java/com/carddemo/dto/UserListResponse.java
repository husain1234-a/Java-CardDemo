package com.carddemo.dto;

import java.util.List;

public class UserListResponse {
    private List<UserDto> users;
    private int currentPage;
    private boolean hasNextPage;
    private boolean hasPreviousPage;
    private String firstUserId;
    private String lastUserId;

    // Constructors
    public UserListResponse() {}

    public UserListResponse(List<UserDto> users, int currentPage, boolean hasNextPage, 
                           boolean hasPreviousPage, String firstUserId, String lastUserId) {
        this.users = users;
        this.currentPage = currentPage;
        this.hasNextPage = hasNextPage;
        this.hasPreviousPage = hasPreviousPage;
        this.firstUserId = firstUserId;
        this.lastUserId = lastUserId;
    }

    // Getters and Setters
    public List<UserDto> getUsers() { return users; }
    public void setUsers(List<UserDto> users) { this.users = users; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public boolean isHasNextPage() { return hasNextPage; }
    public void setHasNextPage(boolean hasNextPage) { this.hasNextPage = hasNextPage; }

    public boolean isHasPreviousPage() { return hasPreviousPage; }
    public void setHasPreviousPage(boolean hasPreviousPage) { this.hasPreviousPage = hasPreviousPage; }

    public String getFirstUserId() { return firstUserId; }
    public void setFirstUserId(String firstUserId) { this.firstUserId = firstUserId; }

    public String getLastUserId() { return lastUserId; }
    public void setLastUserId(String lastUserId) { this.lastUserId = lastUserId; }
}