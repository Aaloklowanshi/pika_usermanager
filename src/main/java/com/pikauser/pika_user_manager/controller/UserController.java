package com.pikauser.pika_user_manager.controller;

import com.pikauser.pika_user_manager.Exception.CustomDataException;
import com.pikauser.pika_user_manager.dto.Response;
import com.pikauser.pika_user_manager.dto.UserDto;
import com.pikauser.pika_user_manager.entity.User;
import com.pikauser.pika_user_manager.service.UserService;
import com.pikauser.pika_user_manager.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ModelMapper modelMapper;
    private final JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<Response> createUser(@Valid @RequestBody UserDto userRequested, BindingResult bindingResult) {
        try {
            if (bindingResult.hasErrors()) {
                String errors = bindingResult.getAllErrors()
                        .stream()
                        .map(error -> error.getDefaultMessage())
                        .collect(Collectors.joining(", "));
                return new ResponseEntity<>(
                        new Response(null, "Validation failed: " + errors, HttpStatus.BAD_REQUEST),
                        HttpStatus.BAD_REQUEST
                );
            }

            if (userService.userExists(userRequested.getUsername())) {
                return new ResponseEntity<>(
                        new Response(null, "User already exists", HttpStatus.CONFLICT),
                        HttpStatus.CONFLICT
                );
            }

            User user = modelMapper.map(userRequested, User.class);
            user.setInsertTime(System.currentTimeMillis());
            user.setUpdateTime(System.currentTimeMillis());
            user.setStatus("ACTIVE");
            User createdUser = userService.createUser(user);

            UserDto responseDto = modelMapper.map(createdUser, UserDto.class);
            return new ResponseEntity<>(
                    new Response(responseDto, "User created successfully", HttpStatus.CREATED),
                    HttpStatus.CREATED
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    new Response(null, "Error creating user: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Response> loginUser(@RequestBody UserDto userRequested) {
        try {
            if (userRequested.getUsername() == null || userRequested.getPassword() == null) {
                return new ResponseEntity<>(
                        new Response(null, "Username and password are required", HttpStatus.BAD_REQUEST),
                        HttpStatus.BAD_REQUEST
                );
            }

            User user = modelMapper.map(userRequested, User.class);
            User authenticatedUser = userService.authenticateUser(user);

            if (authenticatedUser != null) {
                String token = jwtUtil.generateToken(authenticatedUser.getUsername());
                UserDto responseDto = modelMapper.map(authenticatedUser, UserDto.class);
                responseDto.setPassword(null);

                return new ResponseEntity<>(
                        new Response(
                                new LoginResponse(token, responseDto),
                                "Login successful",
                                HttpStatus.OK
                        ),
                        HttpStatus.OK
                );
            } else {
                return new ResponseEntity<>(
                        new Response(null, "Invalid username or password", HttpStatus.UNAUTHORIZED),
                        HttpStatus.UNAUTHORIZED
                );
            }
        } catch (Exception e) {
            return new ResponseEntity<>(
                    new Response(null, "Error during login: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @GetMapping("/getAllUserSameCompany")
    public ResponseEntity<Response> getAllUserSameCompany(@RequestParam("realCompanyName") @NotBlank final String realCompanyName){
        System.out.println(realCompanyName);
        List<User> users = userService.getAllUsers(realCompanyName);
        List<UserDto> userDtos = users.stream()
                .map(user -> modelMapper.map(user, UserDto.class))
                .collect(Collectors.toList());
        return new ResponseEntity<>(
                new Response(userDtos, "Users retrieved successfully", HttpStatus.OK),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAllCompanyAdmins/{companyName}")
    public ResponseEntity<Response> getAllCompanyAdmins(@PathVariable String companyName){
        List<String> admins = userService.getAllCompanyAdmins(companyName);
        return new ResponseEntity<>(
                new Response(admins, "Company admins retrieved successfully", HttpStatus.OK),
                HttpStatus.OK
        );
    }

    public static class LoginResponse {
        public String token;
        public UserDto user;

        public LoginResponse(String token, UserDto user) {
            this.token = token;
            this.user = user;
        }
    }
    @GetMapping(path = "/v1/username/deleted", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> getUsernameAndIsDeleted(@RequestParam @NotBlank final String username, @RequestParam @NotNull final Boolean deleted, final HttpServletRequest request) {
        try {
            User user = userService.getUsernameAndIsDeleted(username, deleted);
            UserDto userDto = modelMapper.map(user, UserDto.class);
            return ResponseEntity.status(HttpStatus.OK).body(new Response(userDto, "USERNAME_EXISTS", HttpStatus.OK));
        } catch (CustomDataException ex) {
            return ResponseEntity.status(ex.getHttpStatus()).body(new Response(null, ex.getMessage(), ex.getHttpStatus()));
        }
    }
}
