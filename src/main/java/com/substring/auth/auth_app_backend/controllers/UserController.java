package com.substring.auth.auth_app_backend.controllers;


import com.substring.auth.auth_app_backend.dtos.UserDto;
import com.substring.auth.auth_app_backend.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    //create user
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto)
    {
        UserDto saved=userService.createUser(userDto);
       // return ResponseEntity.ok(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    //get all user
    @GetMapping
    public ResponseEntity<Iterable<UserDto>> getAllUsers()
    {

        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getUserByEmail(@PathVariable String email)
    {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

  @PutMapping ("/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable String id, @RequestBody UserDto userDto)
    {
      UserDto updated=userService.updateUser(userDto,id);
      return ResponseEntity.ok(updated);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable String id)
    {
        UserDto user=userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable String id)
    {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}
