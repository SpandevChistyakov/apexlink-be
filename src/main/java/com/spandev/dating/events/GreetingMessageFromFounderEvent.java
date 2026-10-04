package com.spandev.dating.events;

import com.spandev.dating.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class GreetingMessageFromFounderEvent {

    private User newUser;
}
