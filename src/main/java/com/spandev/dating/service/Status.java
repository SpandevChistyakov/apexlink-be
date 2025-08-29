package com.spandev.dating.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
public class Status {

    public static final Status SUCCESS = new Status(200, "SUCCESS");
    public static final Status NETWORK_ERROR = new Status(500, "NETWORK_ERROR");
    public static final Status PORTRAIT_UPDATED = new Status(200, "PORTRAIT_UPDATED");
    public static final Status USER_NOT_FOUND = new Status(404, "USER_NOT_FOUND");

    private int code;

    private String text;
}
