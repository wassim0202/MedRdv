package com.medirvd;

final class Telephone {
    private Telephone() {}

    static String normalize(String value) {
        return value == null ? "" : value.replaceAll("[ .-]", "");
    }

    static boolean valid(String value) {
        return normalize(value).matches("(?:0|[+]212)[567][0-9]{8}");
    }
}
