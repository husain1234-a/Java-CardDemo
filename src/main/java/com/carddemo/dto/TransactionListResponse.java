package com.carddemo.dto;

import java.util.List;

public class TransactionListResponse {
    private List<TransactionDto> transactions;
    private int currentPage;
    private int totalPages;
    private boolean hasNextPage;
    private boolean hasPreviousPage;
    private String firstTransactionId;
    private String lastTransactionId;

    // Constructors
    public TransactionListResponse() {}

    public TransactionListResponse(List<TransactionDto> transactions, int currentPage, 
                                 int totalPages, boolean hasNextPage, boolean hasPreviousPage,
                                 String firstTransactionId, String lastTransactionId) {
        this.transactions = transactions;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        this.hasNextPage = hasNextPage;
        this.hasPreviousPage = hasPreviousPage;
        this.firstTransactionId = firstTransactionId;
        this.lastTransactionId = lastTransactionId;
    }

    // Getters and Setters
    public List<TransactionDto> getTransactions() { return transactions; }
    public void setTransactions(List<TransactionDto> transactions) { this.transactions = transactions; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public boolean isHasNextPage() { return hasNextPage; }
    public void setHasNextPage(boolean hasNextPage) { this.hasNextPage = hasNextPage; }

    public boolean isHasPreviousPage() { return hasPreviousPage; }
    public void setHasPreviousPage(boolean hasPreviousPage) { this.hasPreviousPage = hasPreviousPage; }

    public String getFirstTransactionId() { return firstTransactionId; }
    public void setFirstTransactionId(String firstTransactionId) { this.firstTransactionId = firstTransactionId; }

    public String getLastTransactionId() { return lastTransactionId; }
    public void setLastTransactionId(String lastTransactionId) { this.lastTransactionId = lastTransactionId; }
}