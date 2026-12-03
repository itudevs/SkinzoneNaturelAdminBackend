package com.skinzoneadmin.skinzonenaturel.UserManagement;

import com.skinzoneadmin.skinzonenaturel.Dtos.LoginUserDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.RegisterUserDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.UserDto;
import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    UserService userService;

   @PostMapping("/register")
    public Boolean registerUser(@RequestBody RegisterUserDto user, Authentication authentication) throws IOException {
       return userService.RegisterUser(user,authentication);
   }

    @PostMapping("/login")
    public LoginUserDto Login(Authentication authentication) throws IOException {
        LoginUserDto response=userService.LoginUser(authentication.getName());
        System.out.println(response);
        return response;
    }

    @GetMapping("/user")
    public LoginUserDto GetProfile(Authentication authentication) throws IOException {
        return userService.Profile(authentication.getName());
    }
    @GetMapping("/users")
    public List<UserDto> getUsers(Authentication authentication) throws IOException {
       return userService.getUsers(authentication.getName());
    }
    @PostMapping("/activate/{userId}")
    public Boolean activateUser(@PathVariable Integer userId, Authentication authentication) throws IOException {
       return userService.activateDeactivateUserAccount(authentication.getName(),userId,true);
    }

    @PostMapping("/deactivate/{userId}")
    public Boolean deactivateUser(@PathVariable Integer userId, Authentication authentication) throws IOException {
        return userService.activateDeactivateUserAccount(authentication.getName(),userId,false);
    }
    @PostMapping("/set/admin/{userId}")
    public void makeAdmin(@PathVariable Integer userId,Authentication authentication) throws IOException {
       userService.changeUserRole(UserRole.ADMIN,authentication.getName(),userId);
    }
}
