package com.spandev.dating.mapper;

import com.spandev.dating.dto.UserDto;
import com.spandev.dating.dto.UserEntityDto;
import com.spandev.dating.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Mapper
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    User dtoToUser(UserDto dto);

    UserEntityDto userToEntityDto(User user);

    default LocalDate mapBirthDate(String date) {

        String datePart = date.substring(0, 10);
        return LocalDate.parse(datePart, DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
