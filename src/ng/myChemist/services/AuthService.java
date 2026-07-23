package ng.myChemist.services;

import ng.myChemist.DTOs.requests.LogOutUserRequest;
import ng.myChemist.DTOs.requests.LoginUserRequest;
import ng.myChemist.DTOs.requests.RegisterUserRequest;
import ng.myChemist.DTOs.responses.LogOutUserResponse;
import ng.myChemist.DTOs.responses.LoginUserResponse;
import ng.myChemist.DTOs.responses.RegisterUserResponse;

public interface AuthService {
    RegisterUserResponse register(RegisterUserRequest registerUserRequest);

    LogOutUserResponse logOut(LogOutUserRequest logOutUserRequest);

    LoginUserResponse login(LoginUserRequest loginRequest);
}
