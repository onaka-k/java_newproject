package com.example.demo.service;

import com.example.demo.model.Cmcm20;
import com.example.demo.repo.Cmcm20Repository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final Cmcm20Repository cmcm20Repository;

    public CustomUserDetailsService(Cmcm20Repository cmcm20Repository) {
        this.cmcm20Repository = cmcm20Repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Cmcm20 user = cmcm20Repository.findByUserName(username)
                .filter(v -> !"1".equals(v.getMukouFlag()))
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));

        return new LoginUser(user);
    }
}
