package ng.myChemist.utils;

import ng.myChemist.DTOs.requests.RegisterUserRequest;
import ng.myChemist.DTOs.responses.RegisterUserResponse;
import ng.myChemist.data.models.User;

public class Mappers {
    public static User mapToRegisterUserRequest(RegisterUserRequest registerUserRequest) {
        User user = new User();
        user.setUserName(registerUserRequest.getUserName().toLowerCase());
        user.setFullName(registerUserRequest.getFullName());
        user.setPassword(registerUserRequest.getPassword());
        return user;
    }

    public static RegisterUserResponse mapToRegisterUserResponse(User user) {
        RegisterUserResponse response = new RegisterUserResponse();
        response.setUserName(user.getUserName().toLowerCase());
        response.setFullName(user.getFullName());
        return response;
    }
}
