package com.supportIQ.user_service.Controllers;

import com.supportIQ.user_service.Dtos.UsersRequest;
import com.supportIQ.user_service.Entities.Users;
import com.supportIQ.user_service.Services.UsersService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/users")
public class UsersController {
    private final UsersService service;

    public UsersController(UsersService service) {
        this.service = service;
    }

    @PostMapping("")
    public ResponseEntity<Users> CreateUsers(@RequestBody UsersRequest users) {

        Users UsersResp = service.createUsers(users);

        if(UsersResp == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(UsersResp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> getUsers(@PathVariable Long id) {

        Users UsersResp = service.getUsers(id);

        if(UsersResp == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(UsersResp);
    }

    @GetMapping("")
    public ResponseEntity<List<Users>> getAllUsers() {

        List<Users> UsersResp = service.getAllUsers();

        if(UsersResp.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(UsersResp);
    }
}
