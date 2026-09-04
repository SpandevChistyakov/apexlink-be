package com.spandev.dating.controller;

import com.spandev.dating.dto.FilterDto;
import com.spandev.dating.enums.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/util")
@RequiredArgsConstructor
public class UtilController {

    @GetMapping("/filters")
    public ResponseEntity<List<FilterDto<?>>> getFilterSettings() {

        List<FilterDto<?>> filterList = new ArrayList<>();

        FilterDto<Goal.GoalDto> goalsDto = new FilterDto<Goal.GoalDto>()
                .setName("goals")
                .setItems(Goal.CATEGORIES);

        FilterDto<Children.ChildrenDto> childrenDto = new FilterDto<Children.ChildrenDto>()
                .setName("children")
                .setItems(Children.CATEGORIES);

        FilterDto<Pets.PetsDto> petsDto = new FilterDto<Pets.PetsDto>()
                .setName("pets")
                .setItems(Pets.CATEGORIES);

        FilterDto<Professions.ProfessionsDto> professionsDto = new FilterDto<Professions.ProfessionsDto>()
                .setName("professions")
                .setItems(Professions.CATEGORIES);

        FilterDto<Interests.InterestsDto> interestsDto = new FilterDto<Interests.InterestsDto>()
                .setName("interests")
                .setItems(Interests.CATEGORIES);

        FilterDto<Smoking.SmokingDto> smokingDto = new FilterDto<Smoking.SmokingDto>()
                .setName("smoking")
                .setItems(Smoking.CATEGORIES);

        FilterDto<Alcohol.AlcoholDto> alcoholDto = new FilterDto<Alcohol.AlcoholDto>()
                .setName("alcohol")
                .setItems(Alcohol.CATEGORIES);

        FilterDto<Languages.LanguagesDto> languagesDto = new FilterDto<Languages.LanguagesDto>()
                .setName("languages")
                .setItems(Languages.CATEGORIES);

        filterList.add(goalsDto);
        filterList.add(childrenDto);
        filterList.add(petsDto);
        filterList.add(professionsDto);
        filterList.add(interestsDto);
        filterList.add(smokingDto);
        filterList.add(alcoholDto);
        filterList.add(languagesDto);

        return ResponseEntity.ok(filterList);
    }
}
