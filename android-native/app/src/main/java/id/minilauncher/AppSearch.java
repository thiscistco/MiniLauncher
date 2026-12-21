package id.minilauncher;

import java.util.Locale;

/** Shared matching logic for application labels and package names. */
final class AppSearch {
    private AppSearch() {}
    static boolean matches(String query, String label, String packageName) {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return !needle.isEmpty() && (label.toLowerCase(Locale.ROOT).contains(needle)
                || packageName.toLowerCase(Locale.ROOT).contains(needle));
    }
}
