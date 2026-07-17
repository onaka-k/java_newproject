package com.example.demo.repo;

import com.example.demo.model.Cmcm23;
import com.example.demo.model.Cmcm23Id;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Cmcm23Repository extends JpaRepository<Cmcm23, Cmcm23Id> {

    List<Cmcm23> findByIdUserIdOrderByJunjoAsc(Integer userId);
}
