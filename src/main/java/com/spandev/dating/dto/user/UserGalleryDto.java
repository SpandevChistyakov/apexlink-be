package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class UserGalleryDto {

    private Long id;

    private String login;

    private String name;

    private String gender;

    private int picsCnt;

    private int age;

    private boolean premium;

    private String avatarDir;

    private List<String> cities;

    private String status; // "online", "was recently"

    // для курсорной пагинации
    @JsonIgnore
    private Long lastActiveEpochMs;
}