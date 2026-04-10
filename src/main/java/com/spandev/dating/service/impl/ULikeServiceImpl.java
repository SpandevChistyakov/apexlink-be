package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserInteractionDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.entity.Likes;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.repository.LikeRepository;
import com.spandev.dating.service.iface.ULikeService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.UtilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.OFFLINE;

@Service
@Slf4j
@RequiredArgsConstructor
public class ULikeServiceImpl implements ULikeService {

    private final LikeRepository likeRepository;

    private final UserService userService;

    private final UserMapper userMapper;

    private final UtilService utilService;

    /**
     * Returns a list of users who liked the current user (incoming likes) with pagination.
     * <p>
     * Used for the "Who Liked Me" screen. Pagination is based on the ID of the likes table record.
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
     *   <li>User navigates to the "Who Liked Me" page</li>
     *   <li>Request pageSize + 1 records to determine if the next page exists</li>
     *   <li>Apply pagination logic (set nextCursor and hasMore)</li>
     *   <li>Extract users who liked the current user (toUser field)</li>
     *   <li>Batch fetch additional data: online status, photo count, preview URLs</li>
     *   <li>Build DTO for each user with their like timestamp (actionTime)</li>
     * </ol>
     *
     * <h3>Example request:</h3>
     * <ol>
     *     <li>First page. Assume 35 users have liked the current user (like id 1...35)</li>
     *     <li>handleULikeQuery(currentUser, 0, 30)</li>
     *     <li>The response returns a list of 30 users, nextCursor = 11, hasMore = true</li>
     *     <li>Second page: handleULikeQuery(currentUser, 11, 30)</li>
     *     <li>The response returns a list of 5 users, nextCursor = null, hasMore = false</li>
     * </ol>
     *
     * @param currentUser the currently authenticated user
     * @param cursor      the minimum ID of the previous page (0 for the first page)
     * @param pageSize    the number of items per page
     * @return InteractionUserResponse containing:
     *         - users: list of user profiles who liked the current user
     *         - nextCursor: ID for requesting the next page
     *         - hasMore: flag indicating whether more pages exist
     */
    @Override
    @Transactional(readOnly = true)
    public InteractionUserResponse handleULikeQuery(User currentUser, int cursor, int pageSize) {

        InteractionUserResponse response = new InteractionUserResponse();
        List<UserInteractionDto> uLikeList = handleULike(currentUser, cursor, pageSize, response);
        response.setUsers(uLikeList);

        return response;
    }

    private List<UserInteractionDto> handleULike(User currentUser, int cursor, int pageSize, InteractionUserResponse response) {

        List<Likes> likes;

        Pageable pageable = PageRequest.of(0, pageSize + 1);

        if (cursor == 0) {
            likes = likeRepository.findULikeFirstPage(currentUser.getId(), pageable);
        } else {
            likes = likeRepository.findULikeNextPage(currentUser.getId(), (long) cursor, pageable);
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

        List<User> uLikeList = likes.stream()
                .map(Likes::getToUser)
                .toList();

        Map<UUID, String> lastSeenTimes = userService.getLastActiveBatch(
                uLikeList.stream().map(User::getUuidId).collect(Collectors.toList())
        );
        Map<Long, Integer> photoCntMap = utilService.getUserPhotoCntBatch(
                uLikeList.stream().map(User::getId).collect(Collectors.toList())
        );

        List<UserInteractionDto> resList;

        Map<Long, UserInteractionUrlsDto> photoUrlsMap = utilService.getInteractionUrlsBatch(uLikeList);
        resList = likes.stream().map(like -> {

            User uLike = like.getToUser();
            String onlineStatus = lastSeenTimes.getOrDefault(uLike.getUuidId(), OFFLINE);
            int photoCnt = photoCntMap.getOrDefault(uLike.getId(), 0);
            UserInteractionUrlsDto urls = photoUrlsMap.getOrDefault(uLike.getId(), null);
            UserInteractionDto dtoUser = userMapper.toUserInteractionDto(uLike);

            dtoUser
                    .setPicsCnt(photoCnt)
                    .setOnlineStatus(onlineStatus)
                    .setUrls(urls)
                    .setActionTime(like.getCreatedAt());

            return dtoUser;
        }).toList();

        return resList;
    }
}
