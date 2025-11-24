package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserGalleryDto {

    private Long id;

    private UUID uuidId;

    private String name;

    private Integer gender;

    private int picsCnt;

    private int age;

    private boolean premium;

    private String avatar;

    private String mainCity;

    private List<String> secondaryCities;

    private String status; // "online", "was recently"

    // для курсорной пагинации
    @JsonIgnore
    private Long lastActiveEpochMs;
}