package com.projects.url_shortener.util;

public class URLShortenerUtil {
    private URLShortenerUtil() {}

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String encode(Long id) {
        try {
            StringBuilder stringBuilder = new StringBuilder();
            while(id > 0) {
                stringBuilder.append(ALPHABET.charAt((int) (id%62)));
                id/=62;
            }
            return stringBuilder.reverse().toString();
        } catch (Exception e) {
            System.out.println("Error while generating an id");
            return null;
        }

    }
}
