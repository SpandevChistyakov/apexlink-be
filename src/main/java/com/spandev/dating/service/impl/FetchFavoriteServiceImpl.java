package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserInteractionDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.entity.Favorite;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.repository.FavoriteRepository;
import com.spandev.dating.service.iface.FetchFavoriteService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.UtilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.OFFLINE;

@Service
@Slf4j
@RequiredArgsConstructor
public class FetchFavoriteServiceImpl implements FetchFavoriteService {

    private final FavoriteRepository favoriteRepository;

    private final UserService userService;

    private final UtilService utilService;

    private final UserMapper userMapper;

    @Override
    public InteractionUserResponse handleFavoriteQuery(User currentUser) {

        InteractionUserResponse response = new InteractionUserResponse();
        List<UserInteractionDto> favoriteList = handleFavorite(currentUser);
        response.setUsers(favoriteList);

        return response;
    }

    private List<UserInteractionDto> handleFavorite(User currentUser) {

        List<Favorite> favorites = favoriteRepository.findByUserUuidId(currentUser.getUuidId());

        List<User> favoriteList = favorites.stream()
                .map(Favorite::getTargetUser)
                .toList();

        Map<UUID, String> lastSeenTimes = userService.getLastActiveBatch(
                favoriteList.stream().map(User::getUuidId).collect(Collectors.toList())
        );
        Map<Long, Integer> photoCntMap = utilService.getUserPhotoCntBatch(
                favoriteList.stream().map(User::getId).collect(Collectors.toList())
        );

        List<UserInteractionDto> resList;

        Map<Long, UserInteractionUrlsDto> photoUrlsMap = utilService.getInteractionUrlsBatch(favoriteList);
        resList = favorites.stream().map(favorite -> {

            User fUser = favorite.getTargetUser();
            String onlineStatus = lastSeenTimes.getOrDefault(fUser.getUuidId(), OFFLINE);
            int photoCnt = photoCntMap.getOrDefault(fUser.getId(), 0);
            UserInteractionUrlsDto urls = photoUrlsMap.getOrDefault(fUser.getId(), null);
            UserInteractionDto dtoUser = userMapper.toUserInteractionDto(fUser);

            dtoUser
                    .setPicsCnt(photoCnt)
                    .setOnlineStatus(onlineStatus)
                    .setUrls(urls)
                    .setActionTime(favorite.getCreatedAt());

            return dtoUser;
        }).toList();

        return resList;
    }
}
