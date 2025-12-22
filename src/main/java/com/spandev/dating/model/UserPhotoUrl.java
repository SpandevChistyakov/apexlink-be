package com.spandev.dating.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserPhotoUrl implements Serializable {

    private UUID userUuid;

    private long expiresAt;

    private int photoAccessVersion;

    private TreeMap<String, Map<String, String>> photoUrls;
}
