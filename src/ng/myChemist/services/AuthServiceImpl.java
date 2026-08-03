package ng.myChemist.services;

import ng.myChemist.dtos.requests.LogOutUserRequest;
import ng.myChemist.dtos.requests.LoginUserRequest;
import ng.myChemist.dtos.requests.RegisterUserRequest;
import ng.myChemist.dtos.responses.LogOutUserResponse;
import ng.myChemist.dtos.responses.LoginUserResponse;
import ng.myChemist.dtos.responses.RegisterUserResponse;
import ng.myChemist.data.models.User;
import ng.myChemist.data.repositories.UserRepository;
import ng.myChemist.data.repositories.UserRepositoryImpl;
import ng.myChemist.exceptions.AuthUserException;

import static ng.myChemist.utils.Mappers.mapToRegisterUserRequest;
import static ng.myChemist.utils.Mappers.mapToRegisterUserResponse;

public class AuthServiceImpl implements AuthService{
    private final UserRepository users = new UserRepositoryImpl();

    @Override
    public RegisterUserResponse register(RegisterUserRequest registerUserRequest) {
        validateCredentials(registerUserRequest);
        User user = mapToRegisterUserRequest(registerUserRequest);
        users.save(user);
        return mapToRegisterUserResponse(user);
    }

    @Override
    public LoginUserResponse login(LoginUserRequest loginRequest) {
        if(users.findUserName(loginRequest.getUserName().toLowerCase().trim()) == null) throw  new AuthUserException("User not found");
        User user = users.findUserName(loginRequest.getUserName().toLowerCase().trim());
        if(!user.getPassword().equals(loginRequest.getPassword().trim())) throw  new AuthUserException("incorrect password");
        user.setLoggedIn(true);
        users.save(user);
        LoginUserResponse response = new LoginUserResponse();
        response.setUserName(user.getUserName());
        return response;
    }

    @Override
    public LogOutUserResponse logOut(LogOutUserRequest logOutUserRequest) {
        User user = users.findUserName(logOutUserRequest.getUserName().toLowerCase().trim());

        if(user == null) throw new AuthUserException("Username not found");

        user.setLoggedIn(false);
        users.save(user);
        LogOutUserResponse response = new LogOutUserResponse();
        response.setUserName(user.getUserName());
        return response;
    }

    private void validateCredentials(RegisterUserRequest registerUserRequest) {
        if(registerUserRequest.getUserName() == null) throw new AuthUserException("Missing Data!!!");
        if(users.findUserName(registerUserRequest.getUserName()) != null) {
            throw new AuthUserException("Already registered!!!") ;
        }
        if(
                registerUserRequest.getFullName() == null||
                        registerUserRequest.getFullName().isEmpty()||
                        registerUserRequest.getFullName().isBlank()||
                        registerUserRequest.getUserName().isBlank()||
                        registerUserRequest.getUserName().isEmpty() ||
                        registerUserRequest.getPassword() == null ||
                        registerUserRequest.getPassword().isEmpty() ||
                        registerUserRequest.getPassword().isBlank()
        ) throw new AuthUserException("Missing User Data!!!");

        validatePassword(registerUserRequest.getPassword());

    }


    private void validatePassword(String password) {
        if(password.length() < 6) throw new AuthUserException("Password must be at least 6 characters long!!!");
    }

}
