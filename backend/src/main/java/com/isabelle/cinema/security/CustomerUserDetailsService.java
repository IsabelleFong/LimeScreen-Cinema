package com.isabelle.cinema.security;

import com.isabelle.cinema.common.exception.UserNotFoundException;
import com.isabelle.cinema.pojo.entity.UserEntity;
import com.isabelle.cinema.server.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // get user entity with given username
        UserEntity userEntity = userMapper.selectByUsername(username);
        if (userEntity == null) {
            throw new UserNotFoundException("User with username : " + username + " does not exists");
        }

        // Ensure the role is prefixed with "ROLE_"
        String roleName = "ROLE_" + userEntity.getRole();  // Prefix role
        List<GrantedAuthority> authorities = AuthorityUtils.createAuthorityList(roleName);

        return new org.springframework.security.core.userdetails.User(
            userEntity.getUsername(),
            userEntity.getPassword(),
                authorities);
    }
}
