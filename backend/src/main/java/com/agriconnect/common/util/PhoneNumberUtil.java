package com.agriconnect.common.util;

import com.agriconnect.common.exception.BadRequestException;

import java.util.regex.Pattern;

public final class PhoneNumberUtil {

    private static final Pattern INDIAN_MOBILE_PATTERN = Pattern.compile("^\\+91[6-9]\\d{9}$");

    private PhoneNumberUtil() {
    }

    public static String normalizeIndianMobile(String rawPhone) {
        if (rawPhone == null || rawPhone.isBlank()) {
            throw new BadRequestException("INVALID_PHONE", "Phone number is required");
        }
        String digits = rawPhone.replaceAll("[^0-9+]", "");
        if (digits.matches("^[6-9]\\d{9}$")) {
            return "+91" + digits;
        }
        if (digits.matches("^91[6-9]\\d{9}$")) {
            return "+" + digits;
        }
        if (digits.matches("^0[6-9]\\d{9}$")) {
            return "+91" + digits.substring(1);
        }
        if (INDIAN_MOBILE_PATTERN.matcher(digits).matches()) {
            return digits;
        }
        throw new BadRequestException("INVALID_PHONE", "Enter a valid 10-digit Indian mobile number");
    }

    public static String mask(String phone) {
        if (phone == null || phone.length() < 6) {
            return "***";
        }
        return phone.substring(0, 4) + "****" + phone.substring(phone.length() - 2);
    }
}
