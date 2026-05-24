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
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserProfileDto implements Serializable {

    @JsonProperty("uuid")
    private UUID uuid;

    @JsonProperty("balance")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer balance;

    @JsonProperty("name")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String name;

    @JsonProperty("email")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String email;

    @JsonProperty("gender")
    private int gender;

    @JsonProperty("avatar")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String avatar;

    @JsonProperty("match")
    private boolean match;

    @JsonProperty("iLike")
    private boolean iLike;

    @JsonProperty("favorite")
    private boolean favorite;

    @JsonProperty("favoriteCnt")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer favoriteCnt;

    @JsonProperty("lastActive")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String lastActive;

    @JsonProperty("birthDate")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDate birthDate;

    @JsonProperty("age")
    private int age;

    @JsonProperty("mainCity")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private CityDto mainCity;

    @JsonProperty("secondaryCities")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CityDto> secondaryCities;

    @JsonProperty("readinessStatuses")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Integer> readinessStatuses;

    @JsonProperty("readinessStatusesSetAt")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Instant readinessStatusesSetAt;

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

    @JsonProperty("goal")
    private int goal;

    @JsonProperty("attachmentType")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer attachmentType;

    @JsonProperty("conflictStyle")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer conflictStyle;

    @JsonProperty("communicationFormat")
    private int communicationFormat;

    @JsonProperty("travelStyle")
    private int travelStyle;

    @JsonProperty("humorStyle")
    private int humorStyle;

    @JsonProperty("socialEnergy")
    private int socialEnergy;

    @JsonProperty("planningStyle")
    private int planningStyle;

    @JsonProperty("lifePace")
    private int lifePace;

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
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer relations;

    @JsonProperty("children")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer children;

    @JsonProperty("smoking")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer smoking;

    @JsonProperty("alcohol")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer alcohol;

    @JsonProperty("pets")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer pets;

    @JsonProperty("premium")
    private boolean premium;

    @JsonProperty("active")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean active;

    @JsonProperty("incognito")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean incognito;

    @JsonProperty("verified")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean verified;

    @JsonProperty("verifiedPhotosCnt")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer verifiedPhotosCnt;

    @JsonProperty("hideFromUnregistered")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean hideFromUnregistered;

    @JsonProperty("hideFromNoPhoto")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean hideFromNoPhoto;

    @JsonProperty("hideFromUnverified")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean hideFromUnverified;

    @JsonProperty("respectMyAgeRange")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean respectMyAgeRange;

    @JsonProperty("notifyMessages")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean notifyMessages;

    @JsonProperty("notifyGuests")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean notifyGuests;

    @JsonProperty("notifyLikes")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean notifyLikes;

    @JsonProperty("notifyGifts")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean notifyGifts;

    @JsonProperty("profileVersion")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer profileVersion;

    @JsonProperty("photoAccessVersion")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer photoAccessVersion;

    @JsonProperty("gifts")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<ProfileGiftDto> gifts;

    @JsonProperty("autoPortrait")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private PortraitDto autoPortrait;

    @JsonProperty("totalViews")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer totalViews;

    @JsonProperty("newViews")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer newViews;

}
