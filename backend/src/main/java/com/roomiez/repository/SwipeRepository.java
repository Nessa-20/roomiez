package com.roomiez.repository;

import com.roomiez.entity.Swipe;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SwipeRepository extends JpaRepository<Swipe, Long> {
    Optional<Swipe> findByActorIdAndTargetId(Long actorId, Long targetId);
    List<Swipe> findByActorId(Long actorId);
    List<Swipe> findByActorIdAndAction(Long actorId, Swipe.Action action);
    List<Swipe> findByTargetIdAndAction(Long targetId, Swipe.Action action);
}
