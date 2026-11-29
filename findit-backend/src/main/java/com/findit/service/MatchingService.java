package com.findit.service;

import com.findit.model.FoundItem;
import com.findit.model.LostReport;
import com.findit.repository.FoundItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Rule-based smart matching (no LLM, no image comparison).
 * Compares the lost report with the finder's text description only and keeps the 2 strongest candidates.
 *
 * Score (max 100): category 25 + brand 25 + colour 20 + keyword overlap 30.
 */
@Service
public class MatchingService {
    public static final int MAX_CANDIDATES = 2;
    public static final int MIN_SCORE = 10;   // low on purpose: the top 2 are always shown if anything is similar

    private final FoundItemRepository foundRepo;

    public MatchingService(FoundItemRepository foundRepo) {
        this.foundRepo = foundRepo;
    }

    private static final Set<String> STOP = Set.of("the", "and", "with", "has", "have", "had", "near", "there", "from",
            "this", "that", "was", "for", "are", "its", "very", "little", "some", "one", "also", "into", "got",
            "lost", "found", "item", "my", "your", "can", "not", "but");

    /** First word of each group is the canonical word. Add more groups to improve matching. */
    private static final String[][] GROUPS = {
            // colours
            {"blue", "navy", "azure", "cobalt", "sky", "teal", "turquoise", "cyan"},
            {"red", "maroon", "crimson", "scarlet", "burgundy"},
            {"black", "jet", "ebony"},
            {"grey", "gray", "silver", "charcoal", "ash"},
            {"green", "olive", "lime", "mint"},
            {"white", "cream", "ivory", "offwhite"},
            {"brown", "tan", "beige", "khaki", "coffee", "chocolate"},
            {"pink", "rose", "magenta"},
            {"yellow", "golden", "gold", "mustard"},
            {"orange", "peach", "coral"},
            {"purple", "violet", "lavender", "lilac"},
            {"multicolour", "multicolor", "colourful", "colorful", "multi"},
            // items
            {"bottle", "flask", "tumbler", "sipper", "thermos", "container", "jug"},
            {"bag", "backpack", "rucksack", "satchel", "handbag", "pouch"},
            {"phone", "mobile", "cellphone", "smartphone", "iphone", "android"},
            {"earphones", "earbuds", "headphones", "headset", "airpods"},
            {"wallet", "purse", "cardholder"},
            {"card", "id", "idcard", "identity", "badge"},
            {"watch", "smartwatch", "wristwatch"},
            {"umbrella", "brolly"},
            {"charger", "adapter", "adaptor", "cable", "cord"},
            {"key", "keys", "keychain", "keyring"},
            {"glasses", "spectacles", "eyeglasses", "sunglasses"},
            {"book", "notebook", "diary", "copy", "register"},
            {"pen", "pencil", "marker"},
            {"laptop", "macbook", "chromebook"},
            {"tablet", "ipad"},
            {"jacket", "coat", "hoodie", "sweater", "sweatshirt"},
            {"shoes", "shoe", "sneakers", "footwear", "sandals", "slippers"},
            {"cap", "hat"},
            {"ring", "bracelet", "chain", "necklace", "jewellery", "jewelry"},
            {"lunchbox", "tiffin", "lunch"},
            {"calculator", "calc"}
    };
    private static final Map<String, String> CANON = new HashMap<>();
    static {
        for (String[] g : GROUPS) for (String w : g) CANON.put(w, g[0]);
    }

    @Transactional(readOnly = true)
    public List<FoundItem> topCandidates(LostReport lost) {
        record Scored(FoundItem item, int score) {}
        return foundRepo.findByStatus(FoundItem.Status.OPEN).stream()
                .filter(f -> !f.getFinder().getId().equals(lost.getOwner().getId()))   // not your own found report
                .map(f -> new Scored(f, score(lost, f)))
                .filter(s -> s.score() >= MIN_SCORE)
                .sorted(Comparator.comparingInt(Scored::score).reversed())
                .limit(MAX_CANDIDATES)
                .map(Scored::item)
                .toList();
    }

    public int score(LostReport l, FoundItem f) {
        int s = 0;
        if (overlaps(l.getCategory(), f.getCategory())) s += 25;
        if (overlaps(l.getBrand(), f.getBrand())) s += 25;
        if (overlaps(l.getColour(), f.getColour())) s += 20;
        Set<String> a = tokens(3, l.getName(), l.getDescription(), l.getFeatures());
        Set<String> b = tokens(3, f.getName(), f.getDescription());
        if (!a.isEmpty() && !b.isEmpty()) {
            long common = a.stream().filter(b::contains).count();
            s += (int) Math.round(30.0 * common / Math.min(a.size(), b.size()));
        }
        return s;
    }

    private boolean overlaps(String x, String y) {
        if (x == null || y == null || x.isBlank() || y.isBlank()) return false;
        Set<String> a = tokens(2, x);
        Set<String> b = tokens(2, y);
        return a.stream().anyMatch(b::contains);
    }

    private Set<String> tokens(int minLen, String... texts) {
        String joined = Arrays.stream(texts).filter(Objects::nonNull).collect(Collectors.joining(" ")).toLowerCase();
        Set<String> out = new LinkedHashSet<>();
        for (String w : joined.split("[^a-z0-9]+")) {
            if (w.length() < minLen || STOP.contains(w)) continue;
            out.add(canonical(w));
        }
        return out;
    }

    private String canonical(String w) {
        if (CANON.containsKey(w)) return CANON.get(w);
        String stem = (w.length() > 3 && w.endsWith("s") && !w.endsWith("ss")) ? w.substring(0, w.length() - 1) : w;
        return CANON.getOrDefault(stem, stem);
    }
}
