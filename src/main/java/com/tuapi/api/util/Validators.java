package com.tuapi.api.util;

import java.util.regex.Pattern;

public class Validators {
    public static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    public static final Pattern HAS_UPPER = Pattern.compile(".*[A-Z].*");
    public static final Pattern PASS = Pattern.compile("(?=.*[A-Za-z])(?=.*\\d).{8,}");
    public static final Pattern FLIGHT = Pattern.compile("^[A-Z]{2,3}[0-9]{3}$");
}