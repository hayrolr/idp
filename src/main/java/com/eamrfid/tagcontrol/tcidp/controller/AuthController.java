package com.eamrfid.tagcontrol.tcidp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Controller
@RequestMapping("/idp")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    /**
     * Displays the login page.
     * This method captures all original OAuth2 parameters from the request and forwards them
     * to the Thymeleaf template, so they can be included in the form submission.
     */
    @GetMapping("/login")
    public String login(Model model, @RequestParam Map<String, String> allParams) {
        model.addAttribute("queryParams", allParams);
        log.debug("Login model attributes: {}", allParams);
        return "login";
    }


    /**
     * Expose the OIDC logout endpoint.
     * This method clean up the session at the IdP and redirect the request to the captured post_logout_redirect_url
     */
    @GetMapping("/logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String redirectUri = request.getParameter("post_logout_redirect_url");
        request.logout();
        if (request.getSession(false) != null) request.getSession(false).invalidate();

        Cookie cookie = new Cookie("JSESSIONID", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        response.addCookie(cookie);

        String target = redirectUri != null ? URLDecoder.decode(redirectUri, StandardCharsets.UTF_8) : "/";
        log.debug("IdP session cleaned up and redirecting to: {}", target);
        response.sendRedirect(target);
    }

}