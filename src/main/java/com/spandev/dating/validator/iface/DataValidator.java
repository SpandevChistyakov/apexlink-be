package com.spandev.dating.validator.iface;

public interface DataValidator {

    boolean validateEmail(String email);

    boolean validateLogin(String login);

    boolean validatePass(String pass);

    boolean validateReserveNewUserToken(int token);

    boolean validateReserveNewUserTimeMark(long timeMark);
}
