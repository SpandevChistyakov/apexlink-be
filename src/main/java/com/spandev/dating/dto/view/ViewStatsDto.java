package com.spandev.dating.dto.view;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ViewStatsDto {

    private int totalViews;

    private int newViews;

}