package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.gift.ProfileGiftDto;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserProfileDto implements Serializable {

    @JsonProperty("uuid")
    private UUID uuid;

    @JsonProperty("balance")
    private Integer balance;

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("gender")
    private int gender;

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

    @JsonProperty("readinessStatuses")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Integer> readinessStatuses;

    @JsonProperty("readinessStatusesSetAt")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private LocalDateTime readinessStatusesSetAt;

    @JsonProperty("aboutMe")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String aboutMe;

    @JsonProperty("aboutPartner")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String aboutPartner;

    @JsonProperty("partnerAgeFrom")
    private int partnerAgeFrom;

    @JsonProperty("partnerAgeTo")
    private int partnerAgeTo;

    @JsonProperty("goals")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Integer> goals;

    @JsonProperty("languages")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Integer> languages;

    @JsonProperty("interests")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Integer> interests;

    @JsonProperty("professions")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Integer> professions;

    @JsonProperty("relations")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer relations;

    @JsonProperty("children")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer children;

    @JsonProperty("smoking")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer smoking;

    @JsonProperty("alcohol")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer alcohol;

    @JsonProperty("pets")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer pets;

    @JsonProperty("premium")
    private boolean premium;

    @JsonProperty("active")
    private Boolean active;

    @JsonProperty("incognito")
    private Boolean incognito;

    @JsonProperty("verified")
    private Boolean verified;

    @JsonProperty("hideFromUnregistered")
    private Boolean hideFromUnregistered;

    @JsonProperty("hideFromNoPhoto")
    private Boolean hideFromNoPhoto;

    @JsonProperty("hideFromUnverified")
    private Boolean hideFromUnverified;

    @JsonProperty("respectMyAgeRange")
    private Boolean respectMyAgeRange;

    @JsonProperty("notifyMessages")
    private Boolean notifyMessages;

    @JsonProperty("notifyGuests")
    private Boolean notifyGuests;

    @JsonProperty("notifyLikes")
    private Boolean notifyLikes;

    @JsonProperty("notifyGifts")
    private Boolean notifyGifts;

    @JsonProperty("profileVersion")
    private Integer profileVersion;

    @JsonProperty("photoAccessVersion")
    private Integer photoAccessVersion;

    @JsonProperty("gifts")
    private List<ProfileGiftDto> gifts;

    @JsonProperty("autoPortrait")
    private PortraitDto autoPortrait;

}
