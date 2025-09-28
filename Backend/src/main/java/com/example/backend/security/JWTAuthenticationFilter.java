package com.example.backend.security;

import com.example.backend.exceptions.JWTExpiredException;
import com.example.backend.exceptions.JWTInvalidException;

import com.example.backend.services.UserDetailService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;
import java.util.Map;

@Service
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JWTUtils jwtUtils;

    @Autowired
    private UserDetailService userDetailService;

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String servletPath = request.getServletPath();
        if (servletPath.equals("/itb-mshop/v2/auth/login") ||
                servletPath.equals("/itb-mshop/v2/auth/register") ||
                servletPath.equals("/itb-mshop/v2/auth/refresh")||
                servletPath.equals("/itb-mshop/v2/auth/verify-email"))  {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader(AUTH_HEADER);

        try {
            if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
                String token = authHeader.substring(BEARER_PREFIX.length());

                jwtUtils.validateTokenOrThrow(token, "ACCESS_TOKEN");

                Map<String, Object> claims = jwtUtils.getJWTClaims(token);

                // --- ตรวจสอบ expired (แก้เป็น seconds → Date) ---
                Object expObj = claims.get("exp");
                Date expDate;
                if (expObj instanceof Long) {
                    expDate = new Date((Long) expObj * 1000);
                } else if (expObj instanceof Integer) {
                    expDate = new Date(((Integer) expObj).longValue() * 1000);
                } else if (expObj instanceof Date) {
                    expDate = (Date) expObj;
                } else {
                    throw new JWTInvalidException("Invalid exp claim type");
                }

                if (expDate.before(new Date())) {
                    throw new JWTExpiredException("Expired JWT token");
                }

                // --- ตรวจสอบ type ---
                if (!"ACCESS_TOKEN".equals(claims.get("typ"))) {
                    throw new JWTInvalidException("Invalid JWT token type");
                }

                String email = claims.get("sub").toString();

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailService.loadUserByUsername(email);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        } catch (JWTInvalidException | JWTExpiredException e) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(e.getMessage());
            return;
        }

        filterChain.doFilter(request, response);
    }
}