package com.example.xample.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {

    @Insert
    long insert(User user);

    @Update
    void update(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserById(int userId);

    @Query("UPDATE users SET avatar = :avatar, avatarType = :avatarType WHERE id = :userId")
    void updateAvatar(int userId, String avatar, String avatarType);

    @Query("UPDATE users SET fullName = :fullName, email = :email WHERE id = :userId")
    void updateProfile(int userId, String fullName, String email);

    @Query("UPDATE users SET password = :password WHERE id = :userId")
    void updatePassword(int userId, String password);

    @Query("DELETE FROM users WHERE id = :userId")
    void deleteUser(int userId);
}

