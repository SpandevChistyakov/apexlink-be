package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserInteractionDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.entity.ProfileView;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.repository.ProfileViewRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.InteractionUserService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InteractionUserServiceImpl implements InteractionUserService {

    private final ProfileViewRepository viewRepository;

    private final UserMapper userMapper;

    private final UserPhotoRepository photoRepository;

    private final UserCacheService cacheService;

    private final UserService userService;

    /**
     * Получение списка гостей профиля с пагинацией
     *
     * <p>Метод используется для отображения раздела "Гости" на фронте.
     * Поддерживает пагинацию на основе курсора (номера страницы).</p>
     *
     * <h3>Параметры пагинации:</h3>
     * <ul>
     *   <li><b>cursor</b> - номер запрашиваемой страницы (0, 1, 2...)</li>
     *   <li><b>pageSize</b> - количество элементов на странице (по умолчанию 30)</li>
     * </ul>
     *
     * <h3>Алгоритм работы:</h3>
     * <ol>
     *   <li><b>Сброс счетчика новых гостей:</b> все непрочитанные просмотры помечаются как checked=true</li>
     *   <li><b>Запрос данных:</b> запрашивается pageSize + 1 записей для определения наличия следующей страницы</li>
     *   <li><b>Формирование ответа:</b>
     *     <ul>
     *       <li>Если записей > pageSize → есть следующая страница (nextCursor = cursor + 1, hasMore = true)</li>
     *       <li>Иначе → последняя страница (nextCursor = null, hasMore = false)</li>
     *     </ul>
     *   </li>
     *   <li><b>Обогащение данных:</b> для каждого гостя добавляется онлайн-статус, URL фото и время просмотра</li>
     * </ol>
     *
     * <h3>Примеры:</h3>
     * <pre>
     * // Запрос первой страницы (30 записей)
     * handleViewsQuery(user, 0, 30);
     *
     * // Запрос второй страницы
     * handleViewsQuery(user, 1, 30);
     * </pre>
     *
     * @param currentUser текущий пользователь (чей профиль просматривали)
     * @param cursor      номер страницы (начиная с 0)
     * @param pageSize    размер страницы
     * @return объект InteractionUserResponse, содержащий:
     * - {@code users} - список гостей (UserInteractionDto)
     * - {@code nextCursor} - номер следующей страницы или null
     * - {@code hasMore} - флаг наличия следующих страниц
     */
    @Override
    @Transactional
    public InteractionUserResponse handleViewsQuery(User currentUser, int cursor, int pageSize) {

        InteractionUserResponse response = new InteractionUserResponse();
        setAllUsersViewsChecked(currentUser);
        List<UserInteractionDto> guests = handleGuests(currentUser, cursor, pageSize, response);
        response.setUsers(guests);

        return response;
    }

    private void setAllUsersViewsChecked(User currentUser) {

        viewRepository.setAllCheckedByUser(currentUser.getId());
    }

    private List<UserInteractionDto> handleGuests(User currentUser, int cursor, int pageSize, InteractionUserResponse response) {

        List<ProfileView> views;

        Pageable pageable = PageRequest.of(cursor, pageSize + 1);

        views = viewRepository.findPage(currentUser.getId(), pageable);
        if (views.size() > pageSize) {
            views = views.subList(0, pageSize);
            response
                    .setNextCursor(cursor + 1)
                    .setHasMore(true);
        } else {
            response
                    .setNextCursor(null)
                    .setHasMore(false);
        }

        return views.stream().map(view -> {

            User viewer = view.getViewer();
            String lastSeen = userService.getLastActive(viewer.getUuidId());
            UserInteractionDto userInteractionDto = userMapper.toUserInteractionDto(viewer);
            userInteractionDto.setPicsCnt(getUserPhotoCnt(viewer));
            UserInteractionUrlsDto urls = cacheService.getPreviewGalleryUrls(viewer);
            userInteractionDto
                    .setOnlineStatus(lastSeen)
                    .setUrls(urls)
                    .setViewedAt(view.getViewedAt());

            return userInteractionDto;
        }).toList();
    }

    private int getUserPhotoCnt(User user) {

        return photoRepository.getPhotoCountByUser(user.getId());
    }
}
