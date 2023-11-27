package com.springsecutiry.Secure.service;

import com.springsecutiry.Secure.entity.User;
import com.springsecutiry.Secure.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GroupUserDetailService implements UserDetailsService {

    @Autowired
    UserRepository repository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> user= repository.findByUserName(username);
        return user.map(GroupUserDetails::new)
                .orElseThrow(()->new UsernameNotFoundException(username+" doesn't exist in system"));
    }
}
