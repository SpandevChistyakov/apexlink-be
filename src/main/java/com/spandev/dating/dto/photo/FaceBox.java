package com.spandev.dating.dto.photo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FaceBox {

    private int x;

    private int y;

    private int width;

    private int height;
}