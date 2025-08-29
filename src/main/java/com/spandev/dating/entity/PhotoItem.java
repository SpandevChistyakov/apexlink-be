//package com.spandev.dating.entity;
//
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.Setter;
//import lombok.experimental.Accessors;
//
//@Entity
//@Getter
//@Setter
//@Accessors(chain = true)
//@Table(name = "photo_item", schema = "v1")
//public class PhotoItem {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PHOTO_ITEM_SEQ")
//    @SequenceGenerator(name = "PHOTO_ITEM_SEQ", sequenceName = "v1.PHOTO_ITEM_SEQ", allocationSize = 1, schema = "v1")
//    @Column(name = "id", nullable = false, unique = true)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "photo")
//    private UserPhoto photo;
//
//    @Column(name = "file_key", nullable = false)
//    private String fileKey;
//
//}
