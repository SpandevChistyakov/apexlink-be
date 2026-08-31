package com.spandev.dating.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class UserVerifiedEvent {

    private UUID uuid;

    private boolean verified;

    private final String type = "UserVerifiedEvent";
}
