package com.example.demo.repo;

import com.example.demo.model.Cmcm20;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface Cmcm20Repository extends JpaRepository<Cmcm20, Integer> {

    Optional<Cmcm20> findByUserName(String userName);

    @Query("select coalesce(max(c.userId), 0) from Cmcm20 c")
    Integer findMaxUserId();
}
