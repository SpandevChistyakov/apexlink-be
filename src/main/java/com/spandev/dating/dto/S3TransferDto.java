package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class S3TransferDto {

    private byte[] fileData;

    private String extension;

    private String fileName;

    private String bucket;

    private String path;
}
