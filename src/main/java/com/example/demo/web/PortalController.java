package com.example.demo.web;

import com.example.demo.service.LoginUser;
import com.example.demo.service.PortalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortalController {

    private final PortalService portalService;

    public PortalController(PortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping("/portal")
    public String portal(@AuthenticationPrincipal LoginUser loginUser, Model model) {
        model.addAttribute("loginUserName", loginUser.getDisplayName());
        model.addAttribute("favorites", portalService.getFavorites(loginUser.getUserId()));
        return "portal";
    }
}
