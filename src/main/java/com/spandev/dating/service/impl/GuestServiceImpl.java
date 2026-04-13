package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserInteractionDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.entity.ProfileView;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.repository.ProfileViewRepository;
import com.spandev.dating.service.iface.GuestService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.CacheUtil;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class GuestServiceImpl implements GuestService {

    private final ProfileViewRepository viewRepository;

    private final UserMapper userMapper;

    private final UtilService utilService;

    private final UserService userService;

    private final CacheUtil cacheUtil;

    /**
     * Получение списка гостей профиля с пагинацией
     *
     * <p>Метод используется для отображения раздела "Гости", "Симпатии" на фронте.
     * Поддерживает пагинацию на основе курсора (id из таблицы profile_view).</p>
     *
     * <h3>Параметры пагинации:</h3>
     * <ul>
     *   <li><b>cursor</b> - минимальный id, выбранный на предыдущей странице (если страница не первая)</li>
     *   <li><b>cursor</b> - для первой страницы с фронта приходит 0</li>
     *   <li><b>pageSize</b> - количество элементов на странице (по умолчанию 30)</li>
     * </ul>
     *
     * <h3>Алгоритм работы:</h3>
     * <ol>
     *   <li><b>Сброс счетчика новых гостей:</b> все непрочитанные просмотры помечаются как checked=true</li>
     *   <li><b>Запрос данных:</b> запрашивается pageSize + 1 записей для определения наличия следующей страницы</li>
     *   <li><b>Формирование ответа:</b>
     *     <ul>
     *       <li>Если записей > pageSize → есть следующая страница (nextCursor = минимальный id на текущей странице, hasMore = true)</li>
     *       <li>Иначе → последняя страница (nextCursor = null, hasMore = false)</li>
     *     </ul>
     *   </li>
     *   <li><b>Обогащение данных:</b> для каждого гостя добавляется онлайн-статус, URL фото и время просмотра</li>
     * </ol>
     *
     * <h3>Примеры:</h3>
     * <pre>
     * // Для примера в таблице 100 строк, все относятся к текущему пользователю, id 1...100
     * // Запрос первой страницы (30 записей)
     * handleViewsQuery(user, 0, 30);
     *
     * // Запрос второй страницы
     * handleViewsQuery(user, 71, 30);
     * </pre>
     *
     * @param currentUser текущий пользователь (чей профиль просматривали)
     * @param cursor      минимальный id в текущей выборке (для первой страницы с фронта приходит 0)
     * @param pageSize    размер страницы
     * @return объект InteractionUserResponse, содержащий:
     * - {@code users} - список гостей (UserInteractionDto)
     * - {@code nextCursor} - минимальный id в текущей выборке
     * - {@code hasMore} - флаг наличия следующих страниц
     */
    @Override
    @Transactional
    public InteractionUserResponse handleViewsQuery(User currentUser, int cursor, int pageSize) {

        InteractionUserResponse response = new InteractionUserResponse();
        int updated = setAllUsersViewsChecked(currentUser);

        if (updated > 0) {

            // If there were new views, then cache should be cleaned
            cacheUtil.clearUserViewCache(currentUser.getUuidId());
        }

        List<UserInteractionDto> guests = handleGuests(currentUser, cursor, pageSize, response);
        response.setUsers(guests);

        return response;
    }

    private int setAllUsersViewsChecked(User currentUser) {

        return viewRepository.setAllCheckedByUser(currentUser.getId());
    }

    private List<UserInteractionDto> handleGuests(User currentUser, int cursor, int pageSize, InteractionUserResponse response) {

        List<ProfileView> views;

        Pageable pageable = PageRequest.of(0, pageSize + 1);

        if (cursor == 0) {
            views = viewRepository.findFirstPage(currentUser.getId(), pageable);
        } else {
            views = viewRepository.findNextPage(currentUser.getId(), (long) cursor, pageable);
        }

        if (views.size() > pageSize) {
            Long nextCursor = views.get(pageSize - 1).getId();
            views = views.subList(0, pageSize);
            response
                    .setNextCursor(nextCursor)
                    .setHasMore(true);
        } else {
            response
                    .setNextCursor(null)
                    .setHasMore(false);
        }

        List<User> viewers = views.stream()
                .map(ProfileView::getViewer)
                .toList();

        Map<UUID, String> lastSeenTimes = userService.getLastActiveBatch(
                viewers.stream().map(User::getUuidId).collect(Collectors.toList())
        );
        Map<Long, Integer> photoCntMap = utilService.getUserPhotoCntBatch(
                viewers.stream().map(User::getId).collect(Collectors.toList())
        );
        Map<Long, UserInteractionUrlsDto> photoUrlsMap = utilService.getInteractionUrlsBatch(viewers);

        return views.stream().map(view -> {

            User viewer = view.getViewer();
            String onlineStatus = lastSeenTimes.getOrDefault(viewer.getUuidId(), OFFLINE);
            int photoCnt = photoCntMap.getOrDefault(viewer.getId(), 0);
            UserInteractionUrlsDto urls = photoUrlsMap.getOrDefault(viewer.getId(), null);
            UserInteractionDto userInteractionDto = userMapper.toUserInteractionDto(viewer);
            userInteractionDto.setPicsCnt(photoCnt);

            userInteractionDto
                    .setOnlineStatus(onlineStatus)
                    .setUrls(urls)
                    .setActionTime(view.getViewedAt());

            return userInteractionDto;
        }).toList();
    }
}
