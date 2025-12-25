package com.spandev.dating.dto;

import com.spandev.dating.entity.UserPhoto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ProcessPhotoDto {

    private UserPhoto main;

    private UserPhoto candidate;
}
