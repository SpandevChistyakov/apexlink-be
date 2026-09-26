package com.spandev.dating.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class NewEmailEvent {

    private String confirmToken;

    private String cancelToken;

    private String oldEmail;

    private String newEmail;

    private String email;

    private String token;

    private String type;
}
