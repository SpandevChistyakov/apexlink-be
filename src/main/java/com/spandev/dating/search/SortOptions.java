package com.spandev.dating.search;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class SortOptions {
    private String field = "lastOnline";
    private Direction direction = Direction.DESC;

    public enum Direction {
        ASC, DESC
    }
}