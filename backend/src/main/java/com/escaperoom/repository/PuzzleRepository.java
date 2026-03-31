package com.escaperoom.repository;

import com.escaperoom.model.Puzzle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PuzzleRepository extends JpaRepository<Puzzle, Long> {
    List<Puzzle> findByRoomIdOrderByOrderIndexAsc(Long roomId);
}
