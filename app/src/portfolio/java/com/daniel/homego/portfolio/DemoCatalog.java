package com.daniel.homego.portfolio;

import com.daniel.homego.Firebase.HomeRealtime.Home;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Fictional listings and favorites. This class has no service or Android dependencies. */
final class DemoCatalog {
    private final Map<String, Home> homes = new LinkedHashMap<>();
    private final Set<String> favorites = new LinkedHashSet<>();

    DemoCatalog() {
        homes.put("coast", listing("Coastal Studio", "Tel Aviv (fictional listing)",
                "A bright studio near the beach, with a kitchenette and space for two.", 320, 390, true, false, true));
        homes.put("hills", listing("Hillside Retreat", "Galilee (fictional listing)",
                "A quiet hillside guesthouse for a weekend away.", 460, 580, true, true, false));
        homes.put("city", listing("City Loft", "Haifa (fictional listing)",
                "An open-plan loft with a desk and a kitchen.", 280, 340, true, false, false));
    }

    static final class Entry {
        final String id;
        final Home home;

        Entry(String id, Home home) {
            this.id = id;
            this.home = home;
        }
    }

    List<Entry> search(String query, String amenity, boolean favoritesOnly) {
        String term = query.trim().toLowerCase(Locale.ROOT);
        List<Entry> matches = new ArrayList<>();
        for (Map.Entry<String, Home> entry : homes.entrySet()) {
            Home home = entry.getValue();
            boolean textMatches = (home.getTitle() + " " + home.getAddress()).toLowerCase(Locale.ROOT).contains(term);
            boolean amenityMatches = "All".equals(amenity)
                    || ("Wi-Fi".equals(amenity) && Boolean.TRUE.equals(home.getWifi()))
                    || ("Pool".equals(amenity) && Boolean.TRUE.equals(home.getPool()))
                    || ("Beach".equals(amenity) && Boolean.TRUE.equals(home.getBeachAccess()));
            if (textMatches && amenityMatches && (!favoritesOnly || favorites.contains(entry.getKey()))) {
                matches.add(new Entry(entry.getKey(), home));
            }
        }
        return matches;
    }

    String add(String title, String location, String description, double weekday, double weekend,
               boolean wifi, boolean pool, boolean beach) {
        String id = UUID.randomUUID().toString();
        restore(id, title, location, description, weekday, weekend, wifi, pool, beach);
        return id;
    }

    void restore(String id, String title, String location, String description, double weekday, double weekend,
                 boolean wifi, boolean pool, boolean beach) {
        if (title.trim().isEmpty() || location.trim().isEmpty() || description.trim().isEmpty()
                || !Double.isFinite(weekday) || !Double.isFinite(weekend) || weekday <= 0 || weekend <= 0) {
            throw new IllegalArgumentException("Enter a title, location, description and positive prices.");
        }
        homes.put(id, listing(title.trim(), location.trim(), description.trim(), weekday, weekend, wifi, pool, beach));
    }

    boolean favorite(String id) {
        return favorites.contains(id);
    }

    boolean toggleFavorite(String id) {
        if (!homes.containsKey(id)) return false;
        if (favorites.remove(id)) return false;
        favorites.add(id);
        return true;
    }

    private static Home listing(String title, String location, String description, double weekday, double weekend,
                                boolean wifi, boolean pool, boolean beach) {
        Home home = new Home();
        home.setTitle(title);
        home.setAddress(location);
        home.setDescription1(description);
        home.setWeekdayPrice(weekday);
        home.setWeekendPrice(weekend);
        home.setWifi(wifi);
        home.setPool(pool);
        home.setBeachAccess(beach);
        return home;
    }
}
