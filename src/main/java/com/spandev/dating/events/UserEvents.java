package com.spandev.dating.events;

public class UserEvents {
    public record UserCreatedEvent(Long userId) {}
    public record UserUpdatedEvent(Long userId) {}
    public record UserDeletedEvent(Long userId) {}
    public record NewUserReserve(String email, String confirmToken, String pass){}
}
