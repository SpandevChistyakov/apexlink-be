package com.spandev.dating.security;

import com.spandev.dating.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class AppUserDetails implements UserDetails {

    private User user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        List<SimpleGrantedAuthority> authorityList = user.getRoleList().stream()
                .flatMap(role ->
                        role.getAuthorityList().stream()
                                .map(authority -> new SimpleGrantedAuthority(authority.getAuthority()))
                )
                .collect(Collectors.toList());

        user.getRoleList().forEach(role ->
                authorityList.add(new SimpleGrantedAuthority(role.getRoleName()))
        );

        return authorityList;
    }

    @Override
    public String getPassword() {

        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {

        return user.getEmailHash();
    }

    @Override
    public boolean isAccountNonExpired() {

        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        return user.getDeletedAt() == null;
    }

    @Override
    public boolean isCredentialsNonExpired() {

        return true;
    }

    @Override
    public boolean isEnabled() {

        return true;
    }
}
