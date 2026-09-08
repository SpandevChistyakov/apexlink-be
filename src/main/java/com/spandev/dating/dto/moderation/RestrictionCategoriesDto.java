package com.spandev.dating.dto.moderation;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.*;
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

    private List<BlockPhotoDescriptionReason.BlockPhotoDescriptionReasonDto> blockDescriptionTypes;

    private List<BlockPhotoReason.BlockPhotoReasonDto> blockPhotoTypes;

    private List<BlockTextReason.BlockTextReasonDto> blockTextTypes;

    private List<BlockVideoReason.BlockVideoReasonDto> blockVideoTypes;

    private List<VerificationPhotoBlockReason.BlockReasonDto> verificationPhotoBlockTypes;
}
