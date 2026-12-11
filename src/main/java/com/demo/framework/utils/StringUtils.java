package com.demo.framework.utils;

public final class StringUtils {
    // Immutable constants are safe to share across parallel test threads.
    public static final String MAKE_APPOINTMENT_HEADING = "Make Appointment";
    public static final String HOME_PAGE_NOT_LOADED = "CURA home page was not loaded";
    public static final String LOGIN_FORM_NOT_DISPLAYED = "Login form was not displayed";
    public static final String APPOINTMENT_HEADING_NOT_DISPLAYED = "Make Appointment heading is not displayed";

    private StringUtils() {
    }
}