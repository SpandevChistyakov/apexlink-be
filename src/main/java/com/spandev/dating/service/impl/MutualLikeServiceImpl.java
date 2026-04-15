package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserInteractionDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.entity.MutualLikes;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.MutualLikesRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.service.iface.MutualLikeService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.UtilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_LIKES_STATS;

@Service
@Slf4j
@RequiredArgsConstructor
public class MutualLikeServiceImpl implements MutualLikeService {

    private final MutualLikesRepository likeRepository;

    private final UserService userService;

    private final UserMapper userMapper;

    private final UtilService utilService;

    private final RedisTemplate<String, String> redisTemplate;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final CacheUtil cacheUtil;

    private final RecoveryStatusCache recoveryStatusCache;
    /**
     * Returns a list of user's mutual likes with pagination.
     * <p>
     * Used for the "Mutual Likes" screen. Pagination is based on the ID of the mutual_likes table record.
     * </p>
     *
     * <h3>Input parameters:</h3>
     * <ul>
     *   <li><b>cursor</b> - minimum ID of the current page (0 for the first page)</li>
     *   <li><b>pageSize</b> - number of items per page (recommended 30)</li>
     * </ul>
     *
     * <h3>Algorithm:</h3>
     * <ol>
     *   <li>User navigates to the Mutual Likes page</li>
     *   <li>Mark all existing mutual likes of the current user as viewed</li>
     *   <li>Invalidate the like statistics cache in Redis (with recovery support in case of Redis failure)</li>
     *   <li>Request pageSize + 1 records to determine if the next page exists</li>
     *   <li>Apply pagination logic (set nextCursor and hasMore)</li>
     *   <li>Build DTO for each user: online status, photo count, preview URLs</li>
     * </ol>
     *
     * <h3>Example request:</h3>
     * <ol>
     *     <li>First page. Assume the user has 40 mutual likes (id 1...40)</li>
     *     <li>handleMutualLikeQuery(currentUser, 0, 30)</li>
     *     <li>The response returns a list of 30 users, nextCursor = 11, hasMore = true</li>
     *     <li>Second page: handleMutualLikeQuery(currentUser, 11, 30)</li>
     *     <li>The response returns a list of 10 users, nextCursor = null, hasMore = false</li>
     * </ol>
     *
     * @param currentUser the currently authenticated user
     * @param cursor      the minimum ID of the previous page (0 for the first page)
     * @param pageSize    the number of items per page
     * @return InteractionUserResponse containing:
     *         - users: list of user profiles with mutual likes
     *         - nextCursor: ID for requesting the next page
     *         - hasMore: flag indicating whether more pages exist
     */
    @Override
    @Transactional
    public InteractionUserResponse handleMutualLikeQuery(User currentUser, int cursor, int pageSize) {

        InteractionUserResponse response = new InteractionUserResponse();
        setAllMutualLikesChecked(currentUser);
        invalidateCache(currentUser);
        List<UserInteractionDto> uLikeList = handleMutualLike(currentUser, cursor, pageSize, response);
        response.setUsers(uLikeList);

        return response;
    }

    private void setAllMutualLikesChecked(User currentUser) {

        log.debug("Set all user mutual likes in checked status. UserUuid: {}", currentUser.getUuidId());
        likeRepository.setMutualLikesCheckedByUserId(currentUser.getId());
    }

    private void invalidateCache(User currentUser) {

        String cacheKey = USER_LIKES_STATS + currentUser.getUuidId();

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            cacheUtil.saveCacheRecoveryOperation(HASH, DELETE, cacheKey, "all");
            return;
        }
        try {

            redisTemplate.delete(cacheKey);
        } catch (Exception e) {

            log.warn("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
            recoveryRepository.setRecoveryStatus(true);

            cacheUtil.saveCacheRecoveryOperation(HASH, DELETE, cacheKey, "all");
        }
    }

    private List<UserInteractionDto> handleMutualLike(User currentUser, int cursor, int pageSize, InteractionUserResponse response) {

        List<MutualLikes> likes;

        Pageable pageable = PageRequest.of(0, pageSize + 1);

        if (cursor == 0) {
            likes = likeRepository.findMutualLikeFirstPage(currentUser.getId(), pageable);
        } else {
            likes = likeRepository.findMutualLikeNextPage(currentUser.getId(), (long) cursor, pageable);
        }

        if (likes.size() > pageSize) {
            Long nextCursor = likes.get(pageSize - 1).getId();
            likes = likes.subList(0, pageSize);
            response
                    .setNextCursor(nextCursor)
                    .setHasMore(true);
        } else {
            response
                    .setNextCursor(null)
                    .setHasMore(false);
        }

        List<User> mutualUsers = likes.stream()
                .map(like ->
                        like.getFirstUser().getUuidId().equals(currentUser.getUuidId()) ?
                                like.getSecondUser() :
                                like.getFirstUser())
                .toList();

        Map<UUID, String> lastSeenTimes = userService.getLastActiveBatch(
                mutualUsers.stream().map(User::getUuidId).collect(Collectors.toList())
        );
        Map<Long, Integer> photoCntMap = utilService.getUserPhotoCntBatch(
                mutualUsers.stream().map(User::getId).collect(Collectors.toList())
        );

        List<UserInteractionDto> resList;

        Map<Long, UserInteractionUrlsDto> photoUrlsMap = utilService.getInteractionUrlsBatch(mutualUsers);
        resList = likes.stream().map(like -> {

            User mutualUser = like.getFirstUser().getUuidId().equals(currentUser.getUuidId()) ?
                    like.getSecondUser() :
                    like.getFirstUser();
            String onlineStatus = lastSeenTimes.getOrDefault(mutualUser.getUuidId(), OFFLINE);
            int photoCnt = photoCntMap.getOrDefault(mutualUser.getId(), 0);
            UserInteractionUrlsDto urls = photoUrlsMap.getOrDefault(mutualUser.getId(), null);
            UserInteractionDto dtoUser = userMapper.toUserInteractionDto(mutualUser);

            dtoUser
                    .setPicsCnt(photoCnt)
                    .setOnlineStatus(onlineStatus)
                    .setUrls(urls)
                    .setActionTime(like.getMatchedAt());

            return dtoUser;
        }).toList();

        return resList;
    }
}
