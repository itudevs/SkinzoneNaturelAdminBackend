package com.skinzoneadmin.skinzonenaturel.UserManagement;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import com.skinzoneadmin.skinzonenaturel.Firebase.FirebaseAuthService;
import org.springframework.stereotype.Service;

@Service
public class SuperUserService {
    private final FirebaseAuthService firebaseAuth;
    public  SuperUserService(FirebaseAuthService firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }
    public String createSuperUser() throws FirebaseAuthException {
        return firebaseAuth.createUser("stackedptyltd@gmail.com","stackedptyltd@Skinzone2026");
    }
}
