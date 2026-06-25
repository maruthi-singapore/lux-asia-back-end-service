package com.smac.luxasia.security;


import com.smac.luxasia.service.LoginService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

//@Component
public class JWTFilter extends OncePerRequestFilter {
    @Autowired
    JWTUtil jwtUtil;
    @Autowired
    LoginService loginService;
    @Autowired
    CustomUserDetailsService customUserDetailsService;
    public static final String ORIGIN = "origin";


    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain) throws ServletException, IOException {

            String tokenInHeader = httpServletRequest.getHeader("authorization");
            String userName = null;
            String token = null;
            if (tokenInHeader != null && tokenInHeader.startsWith("Bearer")) {
                token = tokenInHeader.substring(7);
                userName = jwtUtil.getUsername(token);
            }
            if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(userName);
                if (jwtUtil.validateToken(token, userDetails)) {
                Claims claims=jwtUtil. extractAllClaims(token);
                    httpServletRequest.setAttribute("role", claims.get("role"));
                    httpServletRequest.setAttribute("emailId", claims.get("emailId"));
                    httpServletRequest.setAttribute("country",claims.get("countryName"));
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                }
            }
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }
}


