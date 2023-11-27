package com.springsecutiry.Secure.controller;

import com.springsecutiry.Secure.common.UserConstants;
import com.springsecutiry.Secure.entity.User;
import com.springsecutiry.Secure.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/user")
public class UserContoller {

    Logger logger = LoggerFactory.getLogger(UserContoller.class);


    @Autowired
    private UserRepository repository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/join")
    public String joinGroup(@RequestBody User user){
        user.setRoles(UserConstants.DEFAULT_ROLE);
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        repository.save(user);
        return user.getUserName() + " Saved user successfully. welcome to group";

    }

    @GetMapping("/load")
    @Secured("ROLE_ADMIN")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<User> loadUsers() {
        return repository.findAll();
    }

    @GetMapping("/test")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public String testUserAccess() {
        return "user can only access this !";
    }

    //if user is Admin --> Admin OR Moderator
    //if user is Moderator --> Moderator

    @GetMapping("/access/{userId}/{userRole}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_MODERATOR')")
    public String giveAccessToUser( @PathVariable int userId, @PathVariable String userRole, Principal principal){
        User user = repository.findById(userId).get();
        List<String> activeRoles = getRolesByLoggedInUser(principal);
        String newRole="";
        if(activeRoles.contains(userRole)){
            newRole = user.getRoles() + ","+userRole;
            logger.info("New Role : {}",newRole);
            user.setRoles(newRole);
        }
        repository.save(user);
        return "Hi "+user.getUserName()+" new role assigned you by "+principal.getName();
    }

    private List<String> getRolesByLoggedInUser(Principal principal){
        String roles = getLoggedUser(principal).getRoles();
        List<String> assignedRoles = Stream.of(roles.split(","))
                .collect(Collectors.toList());

        if(assignedRoles.contains("ROLE_ADMIN")){
            return Arrays.stream(UserConstants.ADMIN_ACCESS).collect(Collectors.toList());
        }
        if(assignedRoles.contains("ROLE_MODERATOR")){
            return Arrays.stream(UserConstants.MODERATOR_ACCESS).collect(Collectors.toList());
        }

        return Collections.EMPTY_LIST;
    }
    private User getLoggedUser(Principal principal){
       return repository.findByUserName(principal.getName()).get();
    }
}
