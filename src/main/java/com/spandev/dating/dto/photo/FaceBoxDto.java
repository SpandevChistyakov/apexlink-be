package com.spandev.dating.dto.photo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class FaceBoxDto {

    private Double x;

    private Double y;

    private Double width;

    private Double height;
}