package com.potionrush.backend.repository;

import com.potionrush.backend.model.Player;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<Player, UUID> {

    boolean existsByUsernameIgnoreCase(String username);

    Optional<Player> findByUsernameIgnoreCase(String username);

    List<Player> findByHighestDayGreaterThanOrderByHighestDayDescHighestDayCoinsDescUsernameAsc(
        int minDay,
        Pageable pageable
    );
}
