package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.dto.gift.ProfileGiftDto;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class UserProfileDto {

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

    @JsonProperty("city")
    private String city;

    @JsonProperty("birthDate")
    private String birthDate;

    @JsonProperty("status")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String status;

    @JsonProperty("aboutMe")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String aboutMe;

    @JsonProperty("aboutPartner")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String aboutPartner;

    @JsonProperty("languages")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> languages;

    @JsonProperty("goals")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> goals;

    @JsonProperty("sports")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> sports;

    @JsonProperty("naTele")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> naTele;

    @JsonProperty("relations")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String relations;

    @JsonProperty("children")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String children;

    @JsonProperty("education")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String education;

    @JsonProperty("finance")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String finance;

    @JsonProperty("smoking")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String smoking;

    @JsonProperty("alcohol")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String alcohol;

    @JsonProperty("eyes")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String eyes;

    @JsonProperty("hair")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String hair;

    @JsonProperty("pets")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String pets;

    @JsonProperty("house")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String house;

    @JsonProperty("college")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String college;

    @JsonProperty("yearOfIssue")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer yearOfIssue;

    @JsonProperty("activity")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String activity;

    @JsonProperty("jobTitle")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String jobTitle;

    @JsonProperty("auto")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Boolean auto;

    @JsonProperty("weight")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer weight;

    @JsonProperty("height")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer height;

    @JsonProperty("verified")
    private boolean verified;

    @JsonProperty("premium")
    private boolean premium;

    @JsonProperty("photo")
    private List<String> photo;

    @JsonProperty("gifts")
    private List<ProfileGiftDto> gifts;

    // *************
    // AutoPortrait
    // *************

    @JsonProperty("portraitEducation")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String portraitEducation;

    @JsonProperty("music")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String music;

    @JsonProperty("films")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String films;

    @JsonProperty("books")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String books;

    @JsonProperty("dishes")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String dishes;

    @JsonProperty("cities")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String cities;

    @JsonProperty("flowers")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String flowers;

    @JsonProperty("activities")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String activities;

    @JsonProperty("places")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String places;

    @JsonProperty("bestInLife")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String bestInLife;

    @JsonProperty("worseInLife")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String worseInLife;

    @JsonProperty("qualitiesInPeople")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String qualitiesInPeople;

    @JsonProperty("canForgive")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String canForgive;

    @JsonProperty("religion")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String religion;

    @JsonProperty("uBest")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String uBest;

    @JsonProperty("uWorse")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String uWorse;

    @JsonProperty("uWork")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String uWork;

    @JsonProperty("avanturAct")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String avanturAct;

    @JsonProperty("swear")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String swear;
}
