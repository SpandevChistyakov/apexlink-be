//package com.spandev.dating.service.impl;
//
//import com.spandev.dating.dto.user.UserInteractionDto;
//import com.spandev.dating.dto.user.UserInteractionUrlsDto;
//import com.spandev.dating.entity.User;
//import com.spandev.dating.mapper.UserMapper;
//import com.spandev.dating.model.InteractionUserResponse;
//import com.spandev.dating.model.RecoveryStatusCache;
//import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
//import com.spandev.dating.service.iface.UserService;
//import com.spandev.dating.service.util.CacheUtil;
//import com.spandev.dating.service.util.UtilService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.time.LocalDate;
//import java.time.Period;
//import java.time.ZoneId;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//import static com.spandev.dating.constant.Constants.*;
//import static com.spandev.dating.constant.RedisKey.USER_LIKES_STATS;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class AdmirersServiceImpl implements AdmirersService {
//
//    private final LikeRepository likeRepository;
//
//    private final UserService userService;
//
//    private final UserMapper userMapper;
//
//    private final UtilService utilService;
//
//    private final RedisTemplate<String, String> redisTemplate;
//
//    private final RedisTemplateRecoveryRepository recoveryRepository;
//
//    private final CacheUtil cacheUtil;
//
//    private final RecoveryStatusCache recoveryStatusCache;
//
//
//    /**
//     * Retrieves a paginated list of users who liked the current user.
//     *
//     * <p>This method is used for the "Admirers" screen. Pagination is based on the like ID.</p>
//     *
//     * <h3>Input Parameters:</h3>
//     * <ul>
//     *   <li><b>cursor</b> - ID of the last seen like (0 for first page)</li>
//     *   <li><b>pageSize</b> - number of items per page (recommended 30)</li>
//     * </ul>
//     *
//     * <h3>Processing Flow:</h3>
//     * <ol>
//     *   <li>Mark all existing likes as checked (clears notification badge)</li>
//     *   <li>Fetch pageSize + 1 records to determine if there are more pages</li>
//     *   <li>Apply pagination logic (set nextCursor and hasMore)</li>
//     *   <li>For premium users: return full profile data with clear photo URLs</li>
//     *   <li>For non-premium users: return only blurred photo URLs</li>
//     * </ol>
//     *
//     * @param currentUser the authenticated user viewing their admirers
//     * @param cursor      ID of the last seen like (0 for first page)
//     * @param pageSize    number of items per page
//     * @return InteractionUserResponse containing:
//     * - users: list of admirer profiles
//     * - nextCursor: ID for the next page request
//     * - hasMore: whether more pages exist
//     */
//    @Override
//    @Transactional
//    public InteractionUserResponse handleAdmirersQuery(User currentUser, int cursor, int pageSize) {
//
//        InteractionUserResponse response = new InteractionUserResponse();
//        setAllLikesChecked(currentUser);
//        invalidateCache(currentUser);
//        List<UserInteractionDto> admirers = handleAdmirers(currentUser, cursor, pageSize, response);
//        response.setUsers(admirers);
//
//        return response;
//    }
//
//    private void setAllLikesChecked(User currentUser) {
//
//        log.debug("Set all user likes in checked status. UserUuid: {}", currentUser.getUuidId());
//        likeRepository.setAllLikesCheckedByUser(currentUser.getId());
//    }
//
//    private void invalidateCache(User currentUser) {
//
//        String cacheKey = USER_LIKES_STATS + currentUser.getUuidId();
//
//        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
//        if (recoveryInProgress) {
//
//            cacheUtil.saveCacheRecoveryOperation(HASH, DELETE, cacheKey, "all");
//            return;
//        }
//        try {
//
//            redisTemplate.delete(cacheKey);
//        } catch (Exception e) {
//
//            log.warn("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
//            recoveryRepository.setRecoveryStatus(true);
//
//            cacheUtil.saveCacheRecoveryOperation(HASH, DELETE, cacheKey, "all");
//        }
//    }
//
//    private List<UserInteractionDto> handleAdmirers(User currentUser, int cursor, int pageSize, InteractionUserResponse response) {
//
//        List<Likes> likes;
//
//        Pageable pageable = PageRequest.of(0, pageSize + 1);
//
//        if (cursor == 0) {
//            likes = likeRepository.findFirstPage(currentUser.getId(), pageable);
//        } else {
//            likes = likeRepository.findNextPage(currentUser.getId(), (long) cursor, pageable);
//        }
//
//        if (likes.size() > pageSize) {
//            Long nextCursor = likes.get(pageSize - 1).getId();
//            likes = likes.subList(0, pageSize);
//            response
//                    .setNextCursor(nextCursor)
//                    .setHasMore(true);
//        } else {
//            response
//                    .setNextCursor(null)
//                    .setHasMore(false);
//        }
//
//        List<User> admirers = likes.stream()
//                .map(Likes::getFromUser)
//                .toList();
//
//        List<UserInteractionDto> resList;
//
//        if (isPremiumActive(currentUser)) {
//
//            Map<UUID, String> lastSeenTimes = userService.getLastActiveBatch(
//                    admirers.stream().map(User::getUuidId).collect(Collectors.toList())
//            );
//
//            Map<Long, Integer> photoCntMap = utilService.getUserPhotoCntBatch(
//                    admirers.stream().map(User::getId).collect(Collectors.toList())
//            );
//
//            Map<Long, UserInteractionUrlsDto> photoUrlsMap = utilService.getInteractionUrlsBatch(admirers);
//            resList = likes.stream().map(like -> {
//
//                User admirer = like.getFromUser();
//                String onlineStatus = lastSeenTimes.getOrDefault(admirer.getUuidId(), OFFLINE);
//                int photoCnt = photoCntMap.getOrDefault(admirer.getId(), 0);
//                UserInteractionUrlsDto urls = photoUrlsMap.getOrDefault(admirer.getId(), null);
//                UserInteractionDto dtoUser = userMapper.toUserInteractionDto(admirer);
//
//                dtoUser
//                        .setPicsCnt(photoCnt)
//                        .setOnlineStatus(onlineStatus)
//                        .setUrls(urls)
//                        .setActionTime(like.getCreatedAt());
//
//                return dtoUser;
//            }).toList();
//        } else {
//
//            Map<Long, UserInteractionUrlsDto> blurredUrlsMap =
//                    utilService.getInteractionBlurredUrlsBatch(admirers);
//
//            // Return blurred avatars for non-premium users
//            resList = likes.stream().map(like -> {
//
//                User admirer = like.getFromUser();
//                int admirerAge = Period.between(admirer.getBirthDate(), LocalDate.now(ZoneId.of("UTC"))).getYears();
//                boolean premium = admirer.getPremium() != null && admirer.getPremium().isAfter(Instant.now());
//
//                UserInteractionDto dtoUser = new UserInteractionDto();
//                dtoUser
//                        .setName(admirer.getName())
//                        .setAge(admirerAge)
//                        .setPremium(premium)
//                        .setMainCity(admirer.getMainCity().getName())
//                        .setUrls(blurredUrlsMap.get(admirer.getId()));
//
//                return dtoUser;
//            }).toList();
//        }
//
//        return resList;
//    }
//
//    private boolean isPremiumActive(User user) {
//
//        return user.getPremium() != null && user.getPremium().isAfter(Instant.now());
//    }
//}
