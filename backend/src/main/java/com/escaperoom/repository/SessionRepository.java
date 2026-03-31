package com.escaperoom.repository;

import com.escaperoom.model.Session;
import com.escaperoom.enums.RoomState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByState(RoomState state);
}
