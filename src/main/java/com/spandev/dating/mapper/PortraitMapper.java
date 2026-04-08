package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

@Mapper(config = CentralMapperConfig.class)
public abstract class PortraitMapper {

    @Autowired
    protected UserRepository userRepository;

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "userId", qualifiedByName = "idToUser")
    public abstract AutoPortrait updateFromDto(PortraitDto dto, @MappingTarget AutoPortrait entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "userId", qualifiedByName = "idToUser")
    public abstract AutoPortrait toEntity(PortraitDto dto);

    @Mapping(target = "userId", source = "user", qualifiedByName = "userToId")
    public abstract PortraitDto toDto(AutoPortrait portrait);

    @Named("idToUser")
    protected User idToUser(Long userId) {

        if (userId == null) {
            return null;
        }
        Optional<User> mbUser = userRepository.findById(userId);
        return mbUser.orElse(null);
    }

    @Named("userToId")
    protected Long userToId(User user) {

        return user == null ? null : user.getId();
    }
}
