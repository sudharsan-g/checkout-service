package com.shopflow.checkout;

import java.util.regex.Pattern;

public final class PhoneValidator {

    /** Indian mobile number: 10 digits, starting with 6-9. */
    private static final Pattern MOBILE = Pattern.compile("^[6-9]\\d{9}$");

    private PhoneValidator() {
    }

    public static boolean isValid(String phone) {
        return phone != null && MOBILE.matcher(phone.trim()).matches();
    }
}
