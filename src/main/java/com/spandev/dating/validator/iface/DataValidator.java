package com.spandev.dating.validator.iface;

public interface DataValidator {

    boolean validateEmail(String email);

    void validatePass(String pass);

    boolean validateReserveNewUserToken(String token);

    boolean validateReserveNewUserTimeMark(long timeMark);

    void validateText(String text, int maxLength);
}
