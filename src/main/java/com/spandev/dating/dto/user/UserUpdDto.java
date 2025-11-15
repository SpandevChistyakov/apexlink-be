package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class UserUpdDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("login")
    private String login;

    @JsonProperty("name")
    private String name;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("avatarDir")
    private String avatarDir;

    @JsonProperty("mainCity")
    private Long mainCity;

    @JsonProperty("secondaryCities")
    private List<Long> secondaryCities;

    @JsonProperty("birthDate")
    private String birthDate;

    @JsonProperty("status")
    private String status;

    @JsonProperty("aboutMe")
    private String aboutMe;

    @JsonProperty("aboutPartner")
    private String aboutPartner;

    @JsonProperty("languages")
    private List<String> languages;

    @JsonProperty("goals")
    private List<String> goals;

    @JsonProperty("sports")
    private List<String> sports;

    @JsonProperty("naTele")
    private List<String> naTele;

    @JsonProperty("relations")
    private String relations;

    @JsonProperty("children")
    private String children;

    @JsonProperty("education")
    private String education;

    @JsonProperty("finance")
    private String finance;

    @JsonProperty("smoking")
    private String smoking;

    @JsonProperty("alcohol")
    private String alcohol;

    @JsonProperty("eyes")
    private String eyes;

    @JsonProperty("hair")
    private String hair;

    @JsonProperty("pets")
    private String pets;

    @JsonProperty("house")
    private String house;

    @JsonProperty("college")
    private String college;

    @JsonProperty("yearOfIssue")
    private Integer yearOfIssue;

    @JsonProperty("activity")
    private String activity;

    @JsonProperty("jobTitle")
    private String jobTitle;

    @JsonProperty("auto")
    private Boolean auto;

    @JsonProperty("weight")
    private Integer weight;

    @JsonProperty("height")
    private Integer height;

}
