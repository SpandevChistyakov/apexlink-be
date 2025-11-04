package com.spandev.dating.search;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class SearchFilters {

    private String gender;

    private IntegerRange age;

    private IntegerRange height;

    private IntegerRange weight;

    private Boolean isOnline;

    private Boolean isVerified;

    private Boolean hasPhoto;

    private List<Integer> regions;

    private List<Integer> cities;

    private List<String> goals;

    private List<String> relations;

    private List<String> children;

    private List<String> pets;

    private List<String> languages;

    private List<String> smoking;

    private List<String> alcohol;

    private List<String> bodyTypes;

    private List<String> eyes;

    private List<String> hairs;

    private List<String> bodyFeatures;

    private List<String> zodiacs;

    private List<String> interests;

    private List<String> education;

    private List<String> activities;

//    private List<String> industries;

    private List<String> incomeLevels;

    private List<String> homeStatuses;

    private List<String> cars;

    private List<String> sports;

}
