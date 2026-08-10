package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class DataContainer<T> {

    private List<T> items = new ArrayList<>();

    private long totalElements;

    private int totalPages;
}
