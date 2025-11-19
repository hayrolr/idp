package com.eamrfid.tagcontrol.tcidp.controller;

//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.GetMapping;
//
//import java.io.IOException;
//import java.net.URLDecoder;
//import java.nio.charset.StandardCharsets;
//
//@Controller
public class LogoutController {

//    private static final Logger log = LoggerFactory.getLogger(LogoutController.class);
//
//    @GetMapping("/idp/logout")
//    public void logout(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
//        String redirectUri = request.getParameter("post_logout_redirect_url");
//        request.logout();
//        if (request.getSession(false) != null) request.getSession(false).invalidate();
//
//        Cookie cookie = new Cookie("JSESSIONID", null);
//        cookie.setMaxAge(0);
//        cookie.setPath("/");
//        cookie.setHttpOnly(true);
//        response.addCookie(cookie);
//
//        String target = redirectUri != null ? URLDecoder.decode(redirectUri, StandardCharsets.UTF_8) : "/";
//        response.sendRedirect(target);
//    }

}