package com.spandev.dating.mapper;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

@Mapper(componentModel = "spring")
public abstract class PortraitMapper {

    @Autowired
    protected UserRepository userRepository;

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "user", source = "user", qualifiedByName = "idToUser")
    public abstract void updatePortraitFromDto(PortraitDto dto, @MappingTarget AutoPortrait entity);

    @Mapping(target = "user", source = "user", qualifiedByName = "idToUser")
    public abstract AutoPortrait dtoToPortrait(PortraitDto dto);

    @Mapping(target = "user", source = "user", qualifiedByName = "userToId")
    public abstract PortraitDto portraitToDto(AutoPortrait portrait);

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
