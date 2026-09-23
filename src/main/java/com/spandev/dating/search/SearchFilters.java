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

    private Boolean isOnline;

    private List<Integer> regions;

    private List<Integer> cities;

    private List<Integer> readinessStatuses;

    private int goal;

    private List<Integer> children;

    private List<Integer> pets;

    private List<Integer> smoking;

    private List<Integer> alcohol;


    // ****************
    // Премиум фильтры
    // ****************
    private List<Integer> languages;

    private List<Integer> interests;

    private List<Integer> professions;

}
