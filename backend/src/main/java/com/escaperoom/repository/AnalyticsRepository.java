package com.escaperoom.repository;

import com.escaperoom.model.Analytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsRepository extends JpaRepository<Analytics, Long> {
    List<Analytics> findByRoomId(Long roomId);
    List<Analytics> findByEscapedTrue();

    @Query("SELECT a FROM Analytics a ORDER BY a.completedAt DESC")
    List<Analytics> findAllOrderedByDate();

    @Query("SELECT COUNT(a) FROM Analytics a WHERE a.roomId = :roomId AND a.escaped = true")
    long countEscapedByRoom(Long roomId);

    @Query("SELECT COUNT(a) FROM Analytics a WHERE a.roomId = :roomId")
    long countTotalByRoom(Long roomId);
}
