package com.spandev.dating.dto.moderation;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.RestrictionType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class RestrictionCategoriesDto {

    private List<RestrictionType.RestrictionTypeDto> restrictionTypes;

    private List<DeletionReason.DeletionReasonDto> reasonTypes;
}
