package com.substring.auth.auth_app_backend.services.Impl;

import com.substring.auth.auth_app_backend.dtos.UserDto;
import com.substring.auth.auth_app_backend.entities.Provider;
import com.substring.auth.auth_app_backend.entities.Role;
import com.substring.auth.auth_app_backend.entities.User;
import com.substring.auth.auth_app_backend.exceptions.ResourceNotFoundException;
import com.substring.auth.auth_app_backend.repositories.RefreshTokenRepository;
import com.substring.auth.auth_app_backend.repositories.RoleRepository;
import com.substring.auth.auth_app_backend.repositories.UserRepository;
import com.substring.auth.auth_app_backend.services.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.substring.auth.auth_app_backend.helpers.UserHelper.parseUUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional
    public UserDto createUser(UserDto userDto) {
       if(userDto.getEmail()==null||userDto.getEmail().isBlank())
       {
           throw new IllegalArgumentException("Email is required");
       }
       if(userRepository.existsByEmail(userDto.getEmail()))
       {
           throw new IllegalArgumentException("User with emaila lready exist");
       }
        if (userDto.getEnable() == null) {
            userDto.setEnable(true);
        }
       User user=modelMapper.map(userDto,User.class);
       user.setProvider(userDto.getProvider()!=null?userDto.getProvider(): Provider.LOCAL);
        Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Default role ROLE_USER not found"));
//        Set<Role> roles= new HashSet<>();
//        roles.add(defaultRole);
//        user.setRoles(roles);
        user.setRoles(new HashSet<>(Set.of(defaultRole)));
       User savedUser=userRepository.save(user);

       return modelMapper.map(savedUser,UserDto.class);

    }

    @Override
    public UserDto getUserByEmail(String email) {
        User user=userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("user not found with given email"));
        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public UserDto updateUser(UserDto userDto, String userId) {
        UUID uuid=parseUUID(userId);
        User user=userRepository.findById(uuid).orElseThrow(()->new ResourceNotFoundException("User not found with the given id"));
    user.setName(userDto.getName());
    user.setEmail(userDto.getEmail());
    user.setPassword(userDto.getPassword());
    userRepository.save(user);
    return modelMapper.map(user,UserDto.class);
    }

    @Override
    @Transactional
    public void deleteUser(String userId) {

        UUID uuid=parseUUID(userId);
        User user=userRepository.findById(uuid).orElseThrow(()->new ResourceNotFoundException("User not found with id"+uuid));
        refreshTokenRepository.deleteByUser(user);
        userRepository.deleteById(uuid);

    }

    @Override
    public UserDto getUserById(String userId) {
       UUID uuid=parseUUID(userId);
       User user= userRepository.findById(uuid).orElseThrow(()->new ResourceNotFoundException("User not found with the id"+uuid));
       return modelMapper.map(user,UserDto.class);
    }

    @Override
    @Transactional
    public Iterable<UserDto> getAllUsers() {
        return userRepository
                .findAll()
                .stream()
                .map(user -> modelMapper.map(user,UserDto.class))
                .toList();
    }


    //user service se related aur bhi function add kr sakte hai
}
