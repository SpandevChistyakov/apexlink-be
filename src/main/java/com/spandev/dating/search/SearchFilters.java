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

    private Boolean isOnline;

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

    private List<Integer> interests;

    private List<Integer> professions;

    private List<Integer> wealth;

    private List<Integer> sports;

}
