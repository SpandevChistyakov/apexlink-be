package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Date;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
public class UserEntityDto {

    private Long userId;

    private String login;

    private String name;

    private String gender;

    private LocalDateTime lastActive;

    private Date birthDate;

    private String avatar;
}
