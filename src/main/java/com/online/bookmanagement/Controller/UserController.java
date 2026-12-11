package com.online.bookmanagement.Controller;


import org.springframework.web.bind.annotation.*;

import com.online.bookmanagement.DTO.UserDTO;
import com.online.bookmanagement.Service.UserService;
import com.online.bookmanagement.entity.User;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public UserDTO registerUser(@RequestBody User user) {
        return service.registerUser(user);
    }

    @GetMapping
    public List<UserDTO> getAllUsers() {
        return service.getAllUsers();
    }
}
