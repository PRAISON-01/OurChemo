package ng.myChemist.controllers;

import ng.myChemist.DTOs.requests.LogOutUserRequest;
import ng.myChemist.DTOs.requests.LoginUserRequest;
import ng.myChemist.DTOs.requests.RegisterUserRequest;
import ng.myChemist.DTOs.responses.LogOutUserResponse;
import ng.myChemist.DTOs.responses.LoginUserResponse;
import ng.myChemist.DTOs.responses.RegisterUserResponse;
import ng.myChemist.services.AuthService;
import ng.myChemist.services.AuthServiceImpl;

public class AuthServiceController {
    private final AuthService authService = new AuthServiceImpl();

    public RegisterUserResponse register(RegisterUserRequest registerUserRequest) {
        return authService.register(registerUserRequest);
    }

    public LoginUserResponse login(LoginUserRequest loginUserRequest) {
        return authService.login(loginUserRequest);
    }

    public LogOutUserResponse logOut(LogOutUserRequest logOutUserRequest) {
        return authService.logOut(logOutUserRequest);
    }
}
