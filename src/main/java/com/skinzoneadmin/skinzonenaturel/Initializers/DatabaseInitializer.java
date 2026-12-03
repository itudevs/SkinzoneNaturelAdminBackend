package com.skinzoneadmin.skinzonenaturel.Initializers;

import com.google.firebase.auth.FirebaseAuthException;
import com.skinzoneadmin.skinzonenaturel.Entities.User;
import com.skinzoneadmin.skinzonenaturel.UserManagement.SuperUserService;
import com.skinzoneadmin.skinzonenaturel.UserManagement.UserRepository;
import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


import java.util.Optional;

@Component
public class DatabaseInitializer implements CommandLineRunner {
    @Autowired
    private SuperUserService superUserService;
    @Autowired
    private UserRepository userRepository;

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);
    @Override
    public void run(String... args)  {
        logger.info("Initializing Database");
        try {
            Optional<User> userOptional=userRepository.findUserByEmail("stackedptyltd@gmail.com");
            if(userOptional.isEmpty()) {
                //create user in firebase
                String uiId= superUserService.createSuperUser();
                //create user in local database
                 User user=new User();
                 user.setRole(UserRole.SUPER);
                 user.setName("stackedptyltd");
                 user.setEmail("stackedptyltd@gmail.com");
                 user.setContactNumber("0754886471");
                 user.setFirebaseUid(uiId);
                 user.setActive(true);
                 user.setSurname("");

                //save user
                userRepository.save(user);
            }
            else{
                logger.info("User already exists");
            }
        }catch (FirebaseAuthException e){
            logger.error("Firebase Auth Error"+e.getMessage());
        }
    }
}
