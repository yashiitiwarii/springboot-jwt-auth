package com.example.auth.filter;

import com.example.auth.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
//we are building a jwt filter that checks that request has a valid JWT token
//onceperrequestfilter ensures that filter runs once per request, each request is checked once

@Component
public class JwtFilter extends OncePerRequestFilter {
    //only revoked once,
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //this method is called before request that is made to app hits the controller
        //FilterChain is the queue of filters that are in spring security
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return;
            //pass to next filters skip jwtvalidation
        }

        String token = authHeader.substring(7);

        try{
            String email = jwtUtil.extractEmail(token);
            String role = jwtUtil.extractRole(token);

            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));



            if(jwtUtil.validateToken(token, email)){
                request.setAttribute("email", email);

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(email, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }


        } catch (Exception e) {
            SecurityContextHolder.getContext();
        }

        filterChain.doFilter(request, response);

    }

}
