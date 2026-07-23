package ng.myChemist.services;

import ng.myChemist.DTOs.requests.LogOutUserRequest;
import ng.myChemist.DTOs.requests.LoginUserRequest;
import ng.myChemist.DTOs.requests.RegisterUserRequest;
import ng.myChemist.DTOs.responses.LogOutUserResponse;
import ng.myChemist.DTOs.responses.LoginUserResponse;
import ng.myChemist.DTOs.responses.RegisterUserResponse;
import ng.myChemist.data.models.User;
import ng.myChemist.data.repositories.UserRepository;
import ng.myChemist.data.repositories.UserRepositoryImpl;

import static ng.myChemist.utils.Mappers.mapToRegisterUserRequest;
import static ng.myChemist.utils.Mappers.mapToRegisterUserResponse;

public class AuthServiceImpl implements AuthService{
    private final UserRepository users = new UserRepositoryImpl();

    @Override
    public RegisterUserResponse register(RegisterUserRequest registerUserRequest) {
        if(users.findUserName(registerUserRequest.getUserName()) != null)
            throw new IllegalArgumentException("Already registered!!!") ;
        User user = mapToRegisterUserRequest(registerUserRequest);
        users.save(user);
        return mapToRegisterUserResponse(user);
    }

    @Override
    public LoginUserResponse login(LoginUserRequest loginRequest) {
        User user = users.findUserName(loginRequest.getUserName());
        if(users.findUserName(loginRequest.getUserName()) == null) throw  new IllegalArgumentException("User not found");
        if(!user.getPassword().equals(loginRequest.getPassword())) throw  new IllegalArgumentException("incorrect password");
        user.setLoggedIn(true);
        users.save(user);
        LoginUserResponse response = new LoginUserResponse();
        response.setUserName(user.getUserName());
        return response;
    }

    @Override
    public LogOutUserResponse logOut(LogOutUserRequest logOutUserRequest) {
        User user = users.findUserName(logOutUserRequest.getUserName());
        if(user == null) throw new IllegalArgumentException("Username not found");
        user.setLoggedIn(false);
        users.save(user);
        LogOutUserResponse response = new LogOutUserResponse();
        response.setUserName(user.getUserName());
        return response;
    }

}
