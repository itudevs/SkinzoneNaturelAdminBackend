package com.skinzoneadmin.skinzonenaturel.UserManagement;

import com.skinzoneadmin.skinzonenaturel.Dtos.LoginUserDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.RegisterUserDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.UserDto;
import com.skinzoneadmin.skinzonenaturel.Entities.User;
import com.skinzoneadmin.skinzonenaturel.Firebase.FirebaseAuthService;
import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    private FirebaseAuthService firebaseAuthService;
    public boolean RegisterUser(RegisterUserDto user, Authentication authentication){
        //find user linked to firebase id to avoid any injection of details from another user
        if(userRepository.findUserByFirebaseUid(authentication.getName()).isEmpty()){
            try {
                User NewUser = new User();
                NewUser.setEmail(user.Email());
                NewUser.setName(user.Name());
                NewUser.setSurname(user.Surname());
                NewUser.setContactNumber(String.valueOf(user.ContactNumber()));
                NewUser.setFirebaseUid(user.Uid());
                NewUser.setRole(UserRole.RECEPTIONIST);
                NewUser.setActive(false);
                userRepository.save(NewUser);
                return true;
            }catch (Exception e){
                System.out.println("Error in RegisterUser");
                return false;
            }
        }
        return false;
    }
    public LoginUserDto LoginUser(String uId){
        //check if user exists
        Optional<User> user = userRepository.findUserByFirebaseUid(uId);
        if(user.isPresent()){
            User foundUser=user.get();
            if(!foundUser.isActive()) return null;
            return new LoginUserDto(foundUser.getEmail(), foundUser.getName(), foundUser.getSurname(), foundUser.getContactNumber(),foundUser.getRole());
        }
        return null;
    }

    public LoginUserDto Profile(String uId){
        //check if user exists
        Optional<User> user = userRepository.findUserByFirebaseUid(uId);
        if(user.isPresent()){
            User foundUser=user.get();
            if(!foundUser.isActive()) return null;
            return new LoginUserDto(foundUser.getEmail(), foundUser.getName(), foundUser.getSurname(), foundUser.getContactNumber(),foundUser.getRole());
        }
        return null;
    }
    public List<UserDto> getUsers(String uiId){
        Optional<User> userAdmin = userRepository.findUserByFirebaseUid(uiId);
        if(userAdmin.isPresent()) {
            if (!userAdmin.get().getRole().equals(UserRole.ADMIN) &&
                    !userAdmin.get().getRole().equals(UserRole.SUPER)) {

                return null;
            }
            System.out.println("User is Super or admin");
            List<User> users = userRepository.findUserByRoleIsOrRoleIs(UserRole.RECEPTIONIST, UserRole.ADMIN);

            if (users.isEmpty()) return null;
            System.out.println("User is found");
            List<UserDto> userDtos = new ArrayList<>();
            for (User user : users) {
                userDtos.add(new UserDto(user.getUserId(), user.getEmail(), user.getName(), user.getSurname(), user.getContactNumber(), user.getRole(),user.isActive()));
            }
            return userDtos;
        }
        return null;
    }
    public Boolean activateDeactivateUserAccount(String uiId,Integer userId,Boolean activateDeactivate){
        Optional<User> userAdmin = userRepository.findUserByFirebaseUid(uiId);
        if(userAdmin.isPresent()) {
            if (!userAdmin.get().getRole().equals(UserRole.ADMIN) &&
                    !userAdmin.get().getRole().equals(UserRole.SUPER)) {

                return null;
            }
            Optional<User> toActivate = userRepository.findById(userId);
            if(toActivate.isPresent()) {
                toActivate.get().setActive(activateDeactivate);
                userRepository.save(toActivate.get());
                return true;
            }

        }
        return false;
    }

    public void changeUserRole(UserRole role, String uiId,Integer userId){
        Optional<User> userAdmin = userRepository.findUserByFirebaseUid(uiId);
        if(userAdmin.isPresent()) {
            if (!userAdmin.get().getRole().equals(UserRole.ADMIN) &&
                    !userAdmin.get().getRole().equals(UserRole.SUPER)) {
                return ;
            }
            System.out.println("User is Super or Admin to change role ");
            Optional<User> userToChange = userRepository.findById(userId);
            if(userToChange.isPresent()) {
                User foundUserToChange=userToChange.get();
                if(foundUserToChange.isActive()){
                    foundUserToChange.setRole(role);
                    userRepository.save(foundUserToChange);

                }
            }

        }
    }

}

