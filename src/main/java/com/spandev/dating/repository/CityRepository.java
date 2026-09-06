package com.spandev.dating.repository;

import com.spandev.dating.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CityRepository extends JpaRepository<City, Long> {

    List<City> findByNameContainingIgnoreCase(String substring);

    @Query("SELECT u.secondaryCities FROM User u WHERE u.id = :userId")
    List<City> getUserSecondaryCities(@Param("userId") Long userId);

    List<City> findByIdIn(List<Long> cityIds);

    @Query("SELECT c.name FROM City c WHERE c.id = :id")
    String findCityNameById(@Param("id") Long id);

    @Query("SELECT c.name FROM City c WHERE c.id IN :cityIds")
    List<String> findCityNamesByIdsIn(@Param("cityIds") List<Long> cityIds);

    City findByName(String name);

    @Query("SELECT c FROM City c JOIN FETCH c.area WHERE c.id = :id")
    City findByIdWithArea(@Param("id") Long id);
}
