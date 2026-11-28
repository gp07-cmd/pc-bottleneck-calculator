package com.bottleneckcalc.domain;
import java.util.List;

public class Recommendation {
    private String componentName;
    private List<StoreLink> storeLinks;

    public Recommendation(String componentName, List<StoreLink> storeLinks) {
        this.componentName = componentName;
        this.storeLinks = storeLinks;
    }

    public String getComponentName() { return componentName; }
    public List<StoreLink> getStoreLinks() { return storeLinks; }
}
