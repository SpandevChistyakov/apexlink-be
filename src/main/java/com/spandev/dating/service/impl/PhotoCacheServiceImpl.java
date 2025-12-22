//package com.spandev.dating.service.impl;
//
//import com.spandev.dating.dto.PhotoDto;
//import com.spandev.dating.entity.User;
//import com.spandev.dating.entity.UserPhoto;
//import com.spandev.dating.mapper.PhotoMapper;
//import com.spandev.dating.repository.UserPhotoRepository;
//import com.spandev.dating.service.iface.PhotoCacheService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.cache.annotation.Cacheable;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class PhotoCacheServiceImpl implements PhotoCacheService {
//
//    private final UserPhotoRepository photoRepository;
//
//    private final PhotoMapper photoMapper;
//
//    @Override
//    @Cacheable(value = "usersPhotoMetaInfo", key = "#user.uuidId")
//    public List<PhotoDto> buildPhotoDtoCached(User user) {
//
//        log.info("Cache miss. Создаю список фото пользователя {}", user.getUuidId());
//
//        List<PhotoDto> resList = new ArrayList<>();
//        List<UserPhoto> userPhotoList = photoRepository.getUserPhotosOrderedById(user.getId());
//
//        for (UserPhoto userPhoto : userPhotoList) {
//
//            resList.add(photoMapper.toDto(userPhoto));
//        }
//
//        return resList;
//    }
//}
