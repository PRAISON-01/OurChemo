package ng.myChemist.services;

import ng.myChemist.dtos.requests.LogOutUserRequest;
import ng.myChemist.dtos.requests.LoginUserRequest;
import ng.myChemist.dtos.requests.RegisterUserRequest;
import ng.myChemist.dtos.responses.LogOutUserResponse;
import ng.myChemist.dtos.responses.LoginUserResponse;
import ng.myChemist.dtos.responses.RegisterUserResponse;

public interface AuthService {
    RegisterUserResponse register(RegisterUserRequest registerUserRequest);

    LogOutUserResponse logOut(LogOutUserRequest logOutUserRequest);

    LoginUserResponse login(LoginUserRequest loginRequest);
}
