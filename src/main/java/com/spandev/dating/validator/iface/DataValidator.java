package com.spandev.dating.validator.iface;

public interface DataValidator {

    boolean validateEmail(String email);

    void validatePass(String pass);

    boolean validateReserveNewUserToken(int token);

    boolean validateReserveNewUserTimeMark(long timeMark);
}
