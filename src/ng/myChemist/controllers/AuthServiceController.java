package ng.myChemist.controllers;

import ng.myChemist.dtos.requests.LogOutUserRequest;
import ng.myChemist.dtos.requests.LoginUserRequest;
import ng.myChemist.dtos.requests.RegisterUserRequest;
import ng.myChemist.dtos.responses.LogOutUserResponse;
import ng.myChemist.dtos.responses.LoginUserResponse;
import ng.myChemist.dtos.responses.RegisterUserResponse;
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
