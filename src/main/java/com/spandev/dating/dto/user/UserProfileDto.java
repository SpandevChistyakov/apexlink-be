package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.gift.ProfileGiftDto;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserProfileDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("uuid")
    private UUID uuid;

    @JsonProperty("name")
    private String name;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("lastActive")
    private Long lastActive;

    @JsonProperty("birthDate")
    private LocalDate birthDate;

    @JsonProperty("age")
    private int age;

    @JsonProperty("mainCity")
    private CityDto mainCity;

    @JsonProperty("secondaryCities")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CityDto> secondaryCities;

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

    @JsonProperty("interests")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> interests;

    @JsonProperty("sports")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> sports;

    @JsonProperty("bodyFeatures")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> bodyFeatures;

    @JsonProperty("activities")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> activities;

    @JsonProperty("relations")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String relations;

    @JsonProperty("children")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String children;

    @JsonProperty("education")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String education;

    @JsonProperty("wealth")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String wealth;

    @JsonProperty("smoking")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String smoking;

    @JsonProperty("alcohol")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String alcohol;

    @JsonProperty("zodiac")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String zodiac;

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

    @JsonProperty("body")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String body;

    @JsonProperty("premium")
    private boolean premium;

    @JsonProperty("vip")
    private boolean vip;

    @JsonProperty("verified")
    private boolean verified;

    @JsonProperty("userPhotos")
    private List<String> userPhotos;

    @JsonProperty("gifts")
    private List<ProfileGiftDto> gifts;

    @JsonProperty("autoPortrait")
    private PortraitDto autoPortrait;

//    // *************
//    // AutoPortrait
//    // *************
//
//    @JsonProperty("portraitEducation")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String portraitEducation;
//
//    @JsonProperty("music")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String music;
//
//    @JsonProperty("films")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String films;
//
//    @JsonProperty("books")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String books;
//
//    @JsonProperty("dishes")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String dishes;
//
//
//
//    @JsonProperty("flowers")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String flowers;
//
//
//
//    @JsonProperty("places")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String places;
//
//    @JsonProperty("bestInLife")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String bestInLife;
//
//    @JsonProperty("worseInLife")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String worseInLife;
//
//    @JsonProperty("qualitiesInPeople")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String qualitiesInPeople;
//
//    @JsonProperty("canForgive")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String canForgive;
//
//    @JsonProperty("religion")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String religion;
//
//    @JsonProperty("uBest")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String uBest;
//
//    @JsonProperty("uWorse")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String uWorse;
//
//    @JsonProperty("uWork")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String uWork;
//
//    @JsonProperty("avanturAct")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String avanturAct;
//
//    @JsonProperty("swear")
//    @JsonInclude(JsonInclude.Include.NON_EMPTY)
//    private String swear;
}
