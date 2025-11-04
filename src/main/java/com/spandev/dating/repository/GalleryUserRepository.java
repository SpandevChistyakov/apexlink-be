//package com.spandev.dating.repository;
//
//import com.spandev.dating.entity.GalleryUser;
//import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
//
//import java.util.List;
//
//public interface GalleryUserRepository extends ElasticsearchRepository<GalleryUser, Long> {
//
//    List<GalleryUser> findComplexMatches(
//            Integer fromYears, Integer toYears,
//            Integer minHeight, Integer maxHeight,
//            Integer minWeight, Integer maxWeight,
//            String gender,
//            Integer region,
//            List<Integer> city,
//            List<String> languages,
//            List<String> goals,
//            List<String> interests,
//            List<String> relations,
//            List<String> education,
//            List<String> activity,
//            List<String> finance,
//            List<String> realEstate,
//            List<String> auto,
//            List<String> children,
//            List<String> pets,
//            List<String> alcohol,
//            List<String> smoking,
//            List<String> body,
//            List<String> sports,
//            List<String> hair,
//            List<String> eyes,
//            List<String> bodyFeatures
//    );
//}
