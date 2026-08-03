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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthServicesTest {
    private UserRepository users;
    private AuthService authService;
    private RegisterUserRequest request;

    @BeforeEach
    public void setUp() {
        users = new UserRepositoryImpl();
        users.deleteAll();
        authService = new AuthServiceImpl();
        request = new RegisterUserRequest();
    }

    @Test
    public void newAuthService_saveUser_userCountIs1() {
        request.setUserName("Praise");
        request.setFullName("Praise Nwankwo");
        request.setPassword("password");

        RegisterUserResponse registerUserResponse =  authService.register(request);
        assertEquals(1, users.count());
    }


    @Test
    public void newAuthServiceTwice_saveUser_throwsError_userCountIs1() {
        AuthService authService = new AuthServiceImpl();
        RegisterUserRequest request = new RegisterUserRequest();

        request.setUserName("@praise");
        request.setFullName("Praise Nwankwo");
        request.setPassword("password");

        authService.register(request);

        request.setUserName("@praise");
        request.setFullName("Praise Nwankwo");
        request.setPassword("password");
        assertThrows(AuthUserException.class, ()-> authService.register(request));
        assertEquals(1, users.count());
    }

    @Test
    public void newAuthService_saveUser_loginUser_IsLoggedIn_True() {
        request.setUserName("@praise");
        request.setFullName("Praise Nwankwo");
        request.setPassword("password");

        RegisterUserResponse result = authService.register(request);
        assertEquals(1,  users.count());

        LoginUserRequest loginRequest = new LoginUserRequest();
        loginRequest.setUserName("@praise");
        loginRequest.setPassword("password");
        authService.login(loginRequest);
        User user = users.findUserName("@praise");
        assertTrue(user.isLoggedIn());
    }

    @Test
    public void newAuthService_loginUser_throwException() {
        LoginUserRequest loginRequest = new LoginUserRequest();
        loginRequest.setUserName("@praise");
        loginRequest.setPassword("password");
        assertThrows(AuthUserException.class, ()-> authService.login(loginRequest));
    }

    @Test
    public void newAuthService_saveUser_loginUser_WrongPassword_throwException() {
        request.setFullName("Praise Nwankwo");
        request.setUserName("@praise");
        request.setPassword("password");

        authService.register(request);
        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setUserName("@praise");
        loginUserRequest.setPassword("pass");
        assertThrows(AuthUserException.class, ()-> authService.login(loginUserRequest));
    }

    @Test
    public void newAuthService_saveUser_LoginUser_LogOutUser_wrongUserName() {
        request.setFullName("Praise Nwankwo");
        request.setUserName("@praise");
        request.setPassword("password");

        authService.register(request);
        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setUserName("@praise");
        loginUserRequest.setPassword("password");

        authService.login(loginUserRequest);
        User user = users.findUserName("@Praise");
        assertTrue(user.isLoggedIn());

        LogOutUserRequest logOutUserRequest = new LogOutUserRequest();
        logOutUserRequest.setUserName("@prais");
        assertThrows(AuthUserException.class, ()-> authService.logOut(logOutUserRequest));

    }

    @Test
    public void newAuthService_saveUser_LoginUser_LogOutUser_isLoggedIn_False() {
        request.setFullName("Praise Nwankwo");
        request.setUserName("@praise");
        request.setPassword("password");

        authService.register(request);
        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setUserName("@praise");
        loginUserRequest.setPassword("password");

        authService.login(loginUserRequest);
        User user = users.findUserName("@Praise");
        assertTrue(user.isLoggedIn());

        LogOutUserRequest logOutUserRequest = new LogOutUserRequest();
        logOutUserRequest.setUserName("@praise");
        authService.logOut(logOutUserRequest);
        assertFalse(user.isLoggedIn());
    }

    @Test
    public void newAuthService_saveUser_fullNameIsNull_throwException() {
        request.setFullName(null);
        request.setUserName("@praise");
        request.setPassword("password");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_fullNameIsEmpty_throwException() {
        request.setFullName("");
        request.setUserName("@praise");
        request.setPassword("password");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_fullNameIsBlank_throwException() {
        request.setFullName("       ");
        request.setUserName("@praise");
        request.setPassword("password");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_userNameIsBlank_throwException() {
        request.setFullName("Kobe Bryant");
        request.setUserName("  ");
        request.setPassword("password");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_userNameIsEmpty_throwException() {
        request.setFullName("Kobe Bryant");
        request.setUserName("");
        request.setPassword("password");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_userNameIsNull_throwException() {
        request.setFullName("Kobe Bryant");
        request.setUserName(null);
        request.setPassword("password");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_passwordIsNull_throwException() {
        request.setFullName("Kobe Bryant");
        request.setUserName("@black_mamba");
        request.setPassword(null);

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_passwordIsEmpty_throwException() {
        request.setFullName("Kobe Bryant");
        request.setUserName("@black_mamba");
        request.setPassword("");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_passWordIsBlank_throwException() {
        request.setFullName("Kobe Bryant");
        request.setUserName("@black_mamba");
        request.setPassword("e");

        assertThrows(AuthUserException.class , ()-> authService.register(request));

    }

    @Test
    public void newAuthService_saveUser_convertedToLowercase() {
        request.setFullName("Kobe Bryant");
        request.setUserName("@black_mamba");
        request.setPassword("password");
        RegisterUserResponse registerUserResponse = authService.register(request);
        assertEquals("kobe bryant", registerUserResponse.getFullName());
    }

    @Test
    public void newAuthService_saveUser_userNameIsNotCaseSensitive() {
        request.setFullName("Kobe Bryant");
        request.setUserName("@blacK_maMba");
        request.setPassword("password");
        RegisterUserResponse registerUserResponse = authService.register(request);
        assertEquals("@black_mamba", registerUserResponse.getUserName());
    }

    @Test
    public void newAuthService_saveUser_userNameIgnoresTrailingSpace() {
        request.setFullName("Kobe Bryant");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("password");
        RegisterUserResponse registerUserResponse = authService.register(request);
        assertEquals("@black_mamba", registerUserResponse.getUserName());
    }

    @Test
    public void newAuthService_saveUser_fullNameNameIgnoresTrailingSpace() {
        request.setFullName("   Kobe Bryant  ");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("password");
        RegisterUserResponse registerUserResponse = authService.register(request);
        assertEquals("@black_mamba", registerUserResponse.getUserName());
    }

    @Test
    public void newAuthService_saveUser_loginUser_userNameIsNotCaseSensitive() {
        request.setFullName("   Kobe Bryant  ");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("password");
        RegisterUserResponse registerUserResponse = authService.register(request);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password");
        loginUserRequest.setUserName("@bLacK_mambA");

        LoginUserResponse loginUserResponse = authService.login(loginUserRequest);

        assertEquals("@black_mamba", loginUserResponse.getUserName());

    }

    @Test
    public void newAuthService_saveUser_loginUser_userNameIgnoresTrailingSpaces() {
        request.setFullName("   Kobe Bryant  ");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("password");
        RegisterUserResponse registerUserResponse = authService.register(request);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password");
        loginUserRequest.setUserName("     @bLacK_mambA    ");

        LoginUserResponse loginUserResponse = authService.login(loginUserRequest);

        assertEquals("@black_mamba", loginUserResponse.getUserName());

    }

    @Test
    public void newAuthService_saveUser_loginUser_passwordIgnoresTrailingSpaces() {
        request.setFullName("   Kobe Bryant  ");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("   password  ");
        RegisterUserResponse registerUserResponse = authService.register(request);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("   password    ");
        loginUserRequest.setUserName("     @bLacK_mambA    ");

        LoginUserResponse loginUserResponse = authService.login(loginUserRequest);

        assertEquals("@black_mamba", loginUserResponse.getUserName());

    }

    @Test
    public void newAuthService_saveUser_loginUser_logOut_userNameIsNotCaseSensitive() {
        request.setFullName("   Kobe Bryant  ");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("   password  ");
        RegisterUserResponse registerUserResponse = authService.register(request);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("   password    ");
        loginUserRequest.setUserName("     @bLacK_mambA    ");

        LoginUserResponse loginUserResponse = authService.login(loginUserRequest);

        assertEquals("@black_mamba", loginUserResponse.getUserName());


        LogOutUserRequest logOutUserRequest = new LogOutUserRequest();
        logOutUserRequest.setUserName("@bLacK_mambA");

        LogOutUserResponse logOutUserResponse = authService.logOut(logOutUserRequest);
        assertEquals("@black_mamba", logOutUserResponse.getUserName());
    }

    @Test
    public void newAuthService_saveUser_loginUser_logOut_userNameIgnoresTrailingSpaces() {
        request.setFullName("   Kobe Bryant  ");
        request.setUserName("    @blacK_maMba    ");
        request.setPassword("   password  ");
        RegisterUserResponse registerUserResponse = authService.register(request);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("   password    ");
        loginUserRequest.setUserName("     @bLacK_mambA    ");

        LoginUserResponse loginUserResponse = authService.login(loginUserRequest);

        assertEquals("@black_mamba", loginUserResponse.getUserName());


        LogOutUserRequest logOutUserRequest = new LogOutUserRequest();
        logOutUserRequest.setUserName("  @bLacK_mambA  ");

        LogOutUserResponse logOutUserResponse = authService.logOut(logOutUserRequest);
        assertEquals("@black_mamba", logOutUserResponse.getUserName());
    }

}
