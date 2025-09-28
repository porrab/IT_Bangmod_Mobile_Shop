package com.example.backend.models;

import com.example.backend.entities.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AuthUser implements UserDetails {
    private final User user;


    public AuthUser(User user) {
        this.user = user;
    }


    public Integer getId() {
        return user.getId();
    }

    public Boolean getIsActive() {return user.getIsActive();}

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getUserType().name()));
    }
    public  String getRole(){return user.getUserType().name();}
    public String getNickName() {
        return user.getNickName();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }
}
