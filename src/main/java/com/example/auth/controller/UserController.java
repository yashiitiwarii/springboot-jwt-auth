package com.example.auth.controller;


import com.example.auth.UserRepository.UserRepository;
import com.example.auth.model.Role;
import com.example.auth.model.User;
import com.example.auth.service.UserService;
import com.example.auth.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.function.Supplier;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public String addUser(@RequestBody User user){
        user.setRole(Role.USER);
        userService.encodePassword(user);

        return "User registered successfully";
    }

   @PostMapping("/login")
    public String loginUser(@RequestBody User user){
        User existingUser = userRepository.findByEmail(user.getEmail()).orElseThrow(() -> new RuntimeException("User Not Found"));

       BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
       if(!bCryptPasswordEncoder.matches(user.getPassword(), existingUser.getPassword())){
           throw new RuntimeException("Enter valid password");
       }

       String token = jwtUtil.generateToken(user.getEmail(), existingUser.getRole());
       return "Login successful. Token: " + token;

   }

   @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(HttpServletRequest request){
        String email = request.getAttribute("email").toString();
        return ResponseEntity.ok("Welcome to your profile " + email);
   } //ResponseEntity is the spring class to send HTTP responses properly

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String adminOnly(){
        return "Admin access granted";
    }

}

