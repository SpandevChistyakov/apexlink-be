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

    private int gender;

    private IntegerRange age;

    private IntegerRange height;

    private IntegerRange weight;

    private Boolean isOnline;

    private Boolean isVerified;

    private Boolean hasPhoto;

    private List<Integer> regions;

    private List<Integer> cities;

    private List<Integer> readinessStatuses;

    private List<Integer> goals;

    private List<Integer> relations;

    private List<Integer> children;

    private List<Integer> pets;

    private List<Integer> languages;

    private List<Integer> smoking;

    private List<Integer> alcohol;

    private List<Integer> bodyTypes;

    private List<Integer> eyes;

    private List<Integer> hairs;

    private List<Integer> bodyFeatures;

    private List<Integer> zodiacs;

    private List<Integer> interests;

    private List<Integer> education;

    private List<Integer> professions;

    private List<Integer> wealth;

    private List<Integer> homeStatuses;

    private List<Integer> cars;

    private List<Integer> sports;

}
