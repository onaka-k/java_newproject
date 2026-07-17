package com.example.demo.service;

import com.example.demo.model.Cmcm20;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class LoginUser implements UserDetails {

    private final Cmcm20 user;

    public LoginUser(Cmcm20 user) {
        this.user = user;
    }

    public Integer getUserId() {
        return user.getUserId();
    }

    public String getDisplayName() {
        String text = user.getUserNameText();
        if (text == null || text.isBlank()) {
            return user.getUserName();
        }
        return text;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUserName();
    }
}
