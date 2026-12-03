package com.skinzoneadmin.skinzonenaturel.Firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import org.springframework.stereotype.Service;

/**
 * Authenticates user token
 */
@Service
public class FirebaseAuthService {
    public FirebaseToken verifyToken(String token) throws FirebaseAuthException {
        return FirebaseAuth.getInstance().verifyIdToken(token);
    }

    /**
     * Verifies token and returns the Uid
     * @param token from frontend application
     * @return Uid
     * @throws FirebaseAuthException if token is not valid
     */
    public String getUserUid(String token) throws FirebaseAuthException {
        FirebaseToken decodedToken =verifyToken(token);
        return decodedToken.getUid();
    }
    /**
     * Allows the creation of the User
     * @param email of user
     * @param password of user
     * return the uiId
     */
    public String createUser(String email,String password) throws FirebaseAuthException {
        UserRecord.CreateRequest createRequest = new UserRecord.CreateRequest().setEmail(email)
                .setEmailVerified(true).setPassword(password);

        UserRecord userRecord = FirebaseAuth.getInstance().createUser(createRequest);
        return userRecord.getUid();
    }
}
