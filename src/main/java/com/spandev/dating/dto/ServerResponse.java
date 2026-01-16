package com.spandev.dating.dto;

import com.spandev.dating.service.util.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ServerResponse<T> {

    private T payload;

    private Status status;
}
