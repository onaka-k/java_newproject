package com.example.demo.service;

import com.example.demo.model.Cmcm23;
import com.example.demo.repo.Cmcm23Repository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PortalService {

    private final Cmcm23Repository cmcm23Repository;

    public PortalService(Cmcm23Repository cmcm23Repository) {
        this.cmcm23Repository = cmcm23Repository;
    }

    public List<Cmcm23> getFavorites(Integer userId) {
        return cmcm23Repository.findByIdUserIdOrderByJunjoAsc(userId);
    }
}
