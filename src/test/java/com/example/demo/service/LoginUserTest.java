package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.demo.model.Cmcm20;
import org.junit.jupiter.api.Test;

class LoginUserTest {

    @Test
    void getDisplayName_正常系_userNameText優先() {
        Cmcm20 user = new Cmcm20();
        user.setUserName("login-id");
        user.setUserNameText("表示名");

        LoginUser loginUser = new LoginUser(user);

        assertEquals("表示名", loginUser.getDisplayName());
    }

    @Test
    void getDisplayName_境界値_userNameText空白ならuserName() {
        Cmcm20 user = new Cmcm20();
        user.setUserName("login-id");
        user.setUserNameText(" ");

        LoginUser loginUser = new LoginUser(user);

        assertEquals("login-id", loginUser.getDisplayName());
    }
}
