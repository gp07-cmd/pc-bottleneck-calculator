package com.bottleneckcalc.domain;

public class StoreLink {
    private String storeName;
    private String searchUrl;
    private boolean isAvailable;
    private boolean isScraped; // Determines if the availability is real data or just a search portal

    public StoreLink(String storeName, String searchUrl, boolean isAvailable, boolean isScraped) {
        this.storeName = storeName;
        this.searchUrl = searchUrl;
        this.isAvailable = isAvailable;
        this.isScraped = isScraped;
    }

    public String getStoreName() { return storeName; }
    public String getSearchUrl() { return searchUrl; }
    public boolean isAvailable() { return isAvailable; }
    public boolean getIsScraped() { return isScraped; }
}
