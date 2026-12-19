package com.epam.medwarehouse.entity.criteria;

import java.util.Locale;

/** Text checks shared by the text search parameters. */
final class Texts {

    private Texts() {
    }

    static String requireText(String value, String what) {
        if (value == null || value.isBlank()) {
            throw new InvalidSearchArgumentException(what + " can't be empty");
        }
        return value.trim();
    }

    static boolean containsIgnoreCase(String text, String fragment) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(fragment.toLowerCase(Locale.ROOT));
    }
}
