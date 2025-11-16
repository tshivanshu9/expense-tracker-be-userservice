package com.userservice.services;

import com.userservice.entities.UserInfo;
import com.userservice.entities.UserInfoDto;
import com.userservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserInfoDto createOrUpdateUser(UserInfoDto userInfoDto) {
        UnaryOperator<UserInfo> updatingUser = user -> {
            user.setFirstName(userInfoDto.getFirstName());
            user.setLastName(userInfoDto.getLastName());
            user.setPhoneNumber(userInfoDto.getPhoneNumber());
            user.setEmail(userInfoDto.getEmail());
            user.setProfilePic(userInfoDto.getProfilePic());
            return userRepository.save(user);
        };

        Supplier<UserInfo> createUser = () -> {
            return userRepository.save(userInfoDto.transformToUseInfo());
        };

        UserInfo userInfo = userRepository.findByUserId(userInfoDto.getUserId())
                .map(updatingUser)
                .orElseGet(createUser);
        log.info("Checking userInfo", userInfo);
        return UserInfoDto.builder().userId(userInfo.getUserId())
                .firstName(userInfo.getFirstName()).lastName(userInfoDto.getLastName())
                .phoneNumber(userInfo.getPhoneNumber()).email(userInfo.getEmail())
                .profilePic(userInfo.getProfilePic()).build();
    }

    public UserInfoDto getUser(UserInfoDto userInfoDto) throws Exception {
        Optional<UserInfo> user = userRepository.findByUserId(userInfoDto.getUserId());
        if (user.isEmpty())
            throw new Exception("User not found");
        UserInfo userInfo = user.get();
        return UserInfoDto.builder().userId(userInfo.getUserId())
                .firstName(userInfo.getFirstName()).lastName(userInfoDto.getLastName())
                .phoneNumber(userInfo.getPhoneNumber()).email(userInfo.getEmail())
                .profilePic(userInfo.getProfilePic()).build();

    }
}
