package com.example.urlshortener.service;

import org.springframework.stereotype.Service;

@Service
public class Base62Service {

    private static final String BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = BASE62.length();

    public String encode(long value) {
        if (value == 0) {
            return String.valueOf(BASE62.charAt(0));
        }

        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            int remainder = (int) (value % BASE);
            sb.append(BASE62.charAt(remainder));
            value /= BASE;
        }
        return sb.reverse().toString();
    }

    public long decode(String str) {
        long value = 0;
        for (char c : str.toCharArray()) {
            value = value * BASE + BASE62.indexOf(c);
        }
        return value;
    }
}
