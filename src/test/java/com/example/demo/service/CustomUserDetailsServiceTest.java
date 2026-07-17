package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.demo.model.Cmcm20;
import com.example.demo.repo.Cmcm20Repository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private Cmcm20Repository cmcm20Repository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void loadUserByUsername_正常系_有効ユーザ() {
        Cmcm20 user = new Cmcm20();
        user.setUserId(10);
        user.setUserName("user1");
        user.setPassword("pass1");
        user.setMukouFlag("0");

        when(cmcm20Repository.findByUserName("user1")).thenReturn(Optional.of(user));

        var result = service.loadUserByUsername("user1");

        assertInstanceOf(LoginUser.class, result);
        assertEquals("user1", result.getUsername());
    }

    @Test
    void loadUserByUsername_異常系_ユーザなし() {
        when(cmcm20Repository.findByUserName("no-user")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("no-user"));
    }

    @Test
    void loadUserByUsername_異常系_無効ユーザ() {
        Cmcm20 user = new Cmcm20();
        user.setUserId(11);
        user.setUserName("disabled");
        user.setPassword("pass");
        user.setMukouFlag("1");

        when(cmcm20Repository.findByUserName("disabled")).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("disabled"));
    }
}
