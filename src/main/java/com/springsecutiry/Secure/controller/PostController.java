package com.springsecutiry.Secure.controller;

import com.springsecutiry.Secure.common.UserConstants;
import com.springsecutiry.Secure.entity.Post;
import com.springsecutiry.Secure.entity.PostStatus;
import com.springsecutiry.Secure.entity.User;
import com.springsecutiry.Secure.repository.PostRepository;
import com.springsecutiry.Secure.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/post")
public class PostController {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;


    @PostMapping("/createPost")
    public ResponseEntity<String> createPost(@RequestBody Post post, Principal principal){

        String roles = getLoggedUser(principal).getRoles();
        List<String> assignedRoles = Stream.of(roles.split(","))
                .collect(Collectors.toList());

        if(assignedRoles.contains("ROLE_ADMIN")
                || assignedRoles.contains("ROLE_MODERATOR")){
            post.setStatus(PostStatus.APPROVED);
        }
        else {
            post.setStatus(PostStatus.PENDING);
        }

        post.setUserName(principal.getName());
        Post ab = postRepository.save(post);
        return new ResponseEntity<>(
                "Post is create with id "+ab.getPostId()+
                        " and waiting for Admins action !", new HttpHeaders(), HttpStatus.CREATED);

    }

    @GetMapping("/approvePost/{postId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_MODERATOR')")
    public ResponseEntity<String> approvePost( @PathVariable int postId){
        Post post = postRepository.findById(postId).get();
        post.setStatus(PostStatus.APPROVED);

        Post ab = postRepository.save(post);

        return new ResponseEntity<>(
                "Post with id "+ab.getPostId()+" is approved ! : Status : "
                        +ab.getStatus(), new HttpHeaders(), HttpStatus.OK);

    }

    @GetMapping("/approveAll")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_MODERATOR')")
    public ResponseEntity<String> approveAll(){

        postRepository.findAll().stream().filter(post-> post.getStatus().equals(PostStatus.PENDING)).forEach(post->{

            post.setStatus(PostStatus.APPROVED);
            postRepository.save(post);
        });

        return new ResponseEntity<>(
                "Approved all post !", new HttpHeaders(), HttpStatus.OK);
    }

    @GetMapping("/rejectPost/{postId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_MODERATOR')")
    public ResponseEntity<String> rejectPost( @PathVariable int postId){
        Post post = postRepository.findById(postId).get();
        post.setStatus(PostStatus.REJECTED);

        Post ab = postRepository.save(post);

        return new ResponseEntity<>(
                "Post with id "+ab.getPostId()+" is approved ! : Status : "+ab.getStatus(), new HttpHeaders(), HttpStatus.CREATED);

    }

    @GetMapping("/rejectAll")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_MODERATOR')")
    public ResponseEntity<String> rejectAll(){

        postRepository.findAll().stream().filter(post-> post.getStatus().equals(PostStatus.PENDING)).forEach(post->{

            post.setStatus(PostStatus.REJECTED);
            Post ab = postRepository.save(post);
        });

        return new ResponseEntity<>(
                "rejected all post !", new HttpHeaders(), HttpStatus.OK);
    }


    @GetMapping("/viewAll")
    public ResponseEntity<List<Post>> viewAll(){
        return new ResponseEntity<>(postRepository.findAll().stream().
                filter(post -> post.getStatus().equals(PostStatus.APPROVED)).collect(Collectors.toList()), new HttpHeaders(), HttpStatus.OK);
    }

    private User getLoggedUser(Principal principal){
        return userRepository.findByUserName(principal.getName()).get();
    }
}
