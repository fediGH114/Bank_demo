package com.bank.support;

import java.security.SecureRandom;

public final class IbanValidator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private IbanValidator() {
    }

    public static String normalize(String iban) {
        return iban == null ? "" : iban.replaceAll("\\s+", "").toUpperCase();
    }

    public static boolean isValid(String raw) {
        String iban = normalize(raw);
        if (iban.length() < 15 || iban.length() > 34) {
            return false;
        }
        if (!iban.matches("[A-Z]{2}[0-9]{2}[A-Z0-9]+")) {
            return false;
        }
        return mod97(iban.substring(4) + iban.substring(0, 4)) == 1;
    }

    public static String format(String raw) {
        String iban = normalize(raw);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iban.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                sb.append(' ');
            }
            sb.append(iban.charAt(i));
        }
        return sb.toString();
    }

    public static String generateTunisian() {
        StringBuilder bban = new StringBuilder("08015"); 
        for (int i = 0; i < 15; i++) {
            bban.append(RANDOM.nextInt(10));
        }
        int check = 98 - mod97(bban + "TN" + "00");
        return String.format("TN%02d%s", check, bban);
    }

    private static int mod97(String s) {
        int mod = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                mod = (mod * 10 + (c - '0')) % 97;
            } else {
                mod = (mod * 100 + (c - 'A' + 10)) % 97;
            }
        }
        return mod;
    }
}
