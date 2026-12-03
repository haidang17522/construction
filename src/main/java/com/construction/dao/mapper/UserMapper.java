package com.construction.dao.mapper;

import com.construction.dao.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository("commonUserMapper")
public interface UserMapper {
    User findByUsername(@Param("username") String username);

    User findByUsernameForLogin(@Param("username") String username);

    User findByEmailForLogin(@Param("email") String email);

    int updateUser(User user);

    int updateUserWithoutTimestamp(User user);

    User findById(@Param("id") Long id);

    boolean isValidUser(String username, String password);

    boolean existsByParams(Map<String, Object> params);

    int insertUser(User user);

    Integer findRowNumberOfId(Map<String, Object> params);

    List<User> getAllUsers(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("orgIds") List<Long> orgIds
    );

    int countByUserIds(@Param("ids") List<Long> ids);

    long countUserActiveByRoleId(Map<String, Object> qryUserByRole);

}
