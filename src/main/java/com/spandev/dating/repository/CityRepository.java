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
}
