package com.spandev.dating.repository;

import com.spandev.dating.entity.Range;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RangeRepository extends JpaRepository<Range, Long> {

    Range findByUser(User user);

    @EntityGraph(attributePaths = "user")
    List<Range> findAllByOrderByIdDesc();
}
