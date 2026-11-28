package com.bottleneckcalc.service;

import com.bottleneckcalc.domain.Recommendation;
import com.bottleneckcalc.domain.StoreLink;
import com.bottleneckcalc.domain.Component;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class AvailabilityService {

    public List<Recommendation> generateRecommendations(List<Component> matches) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        for (Component component : matches) {
            List<StoreLink> storeLinks = new ArrayList<>();
            String query = URLEncoder.encode(component.getName(), StandardCharsets.UTF_8);

            // Amazon & Flipkart (Mock/Search logic directly)
            String amazonUrl = "https://www.amazon.com/s?k=" + query;
            storeLinks.add(new StoreLink("Amazon", amazonUrl, true, false));

            String flipkartUrl = "https://www.flipkart.com/search?q=" + query;
            storeLinks.add(new StoreLink("Flipkart", flipkartUrl, true, false));
            
            // MDComputers
            String mdComputersUrl = "https://mdcomputers.in/index.php?category_id=0&search=" + query + "&route=product%2Fsearch";
            boolean mdAvailable = checkScrapedAvailability(mdComputersUrl);
            storeLinks.add(new StoreLink("MDComputers", mdComputersUrl, mdAvailable, true));

            // Vedant
            String vedantUrl = "https://www.vedantcomputers.com/index.php?route=product/search&search=" + query;
            boolean vedantAvailable = checkScrapedAvailability(vedantUrl);
            storeLinks.add(new StoreLink("Vedant", vedantUrl, vedantAvailable, true));

            // Sort store links: In Stock (Scraped) first, then simulated, then OOS
            storeLinks.sort((a, b) -> {
                // If one is scraped AND available, rank it highest.
                if (a.getIsScraped() && a.isAvailable() && (!b.getIsScraped() || !b.isAvailable())) return -1;
                if (b.getIsScraped() && b.isAvailable() && (!a.getIsScraped() || !a.isAvailable())) return 1;
                // Otherwise keep existing order
                return 0;
            });

            recommendations.add(new Recommendation(component.getName(), storeLinks));
        }
        return recommendations;
    }

    private boolean checkScrapedAvailability(String url) {
        try {
            // Very simple scraper to see if the page explicitly contains generic out of stock terms 
            // vs Add to Cart. Real scrapers need deep DOM parsing but this acts as an effective proxy fallback
            Document doc = Jsoup.connect(url).userAgent("Mozilla/5.0").timeout(2000).get();
            String pageText = doc.text().toLowerCase();
            return !pageText.contains("out of stock") && (pageText.contains("add to cart") || pageText.contains("buy now"));
        } catch (Exception e) {
            // Fast fail (e.g. timeout or bot block) will assume false
            return false;
        }
    }
}
