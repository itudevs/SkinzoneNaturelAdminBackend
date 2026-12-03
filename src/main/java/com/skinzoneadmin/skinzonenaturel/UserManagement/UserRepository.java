package com.skinzoneadmin.skinzonenaturel.UserManagement;

import com.skinzoneadmin.skinzonenaturel.Entities.User;
import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Integer> {

    Optional<User> findUserByFirebaseUid(String uId);
    Optional<User> findUserByEmail(String email);

    List<User> findUserByRoleIsOrRoleIs(UserRole role, UserRole role1);
}
