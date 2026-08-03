package ng.myChemist.services;

import ng.myChemist.data.models.Batch;
import ng.myChemist.data.models.Drug;
import ng.myChemist.data.repositories.*;
import ng.myChemist.dtos.requests.*;
import ng.myChemist.dtos.responses.AddDrugResponse;
import ng.myChemist.dtos.responses.UpdateDrugResponse;
import ng.myChemist.exceptions.AuthUserException;
import ng.myChemist.exceptions.DrugExpiredException;
import ng.myChemist.exceptions.DrugNotFoundException;
import ng.myChemist.exceptions.InsufficentStockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Month;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

public class DrugInventoryServicesTest {

    private AuthService authService;
    private DrugInventoryServices drugInventoryServices;
    private UserRepository users;
    private DrugRepository drugs;
    private BatchRepository batches;

    @BeforeEach
    public void setUp() {
        authService = new AuthServiceImpl();
        drugInventoryServices = new DrugInventoryServicesImpl();
        users  = new UserRepositoryImpl();
        users.deleteAll();
        drugs = new DrugRepositoryImpl();
        drugs.deleteAll();
        batches = new BatchRepositoryImpl();
        batches.deleteAll();
    }

    private void register() {


        RegisterUserRequest registerUserRequest = new RegisterUserRequest();

        registerUserRequest.setUserName("Doc McStuffins");
        registerUserRequest.setFullName("Doc McStuffins");
        registerUserRequest.setPassword("password123");

        authService.register(registerUserRequest);
    }

    private void registerAndLogin() {
        register();
        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password123");
        loginUserRequest.setUserName("Doc McStuffins");

        authService.login(loginUserRequest);
    }

    private void logOut() {
        LogOutUserRequest logOutUserRequest = new LogOutUserRequest();
        logOutUserRequest.setUserName("Doc McStuffins");
        authService.logOut(logOutUserRequest);
    }

    @Test
    public void newDrugService_addDrug_noUserRegistration_throwsException() {
        DrugInventoryServices drugInventoryServices = new DrugInventoryServicesImpl();
        AddDrugRequest request = new AddDrugRequest();

        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(AuthUserException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_RegisterUser_notLoggedIn_addDrug_throwsException() {
        register();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(AuthUserException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_RegisterAndLogIn_addDrug_drugsCountIsOne() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        drugInventoryServices.addDrug(request);
        assertEquals(1, drugs.count());
    }

    @Test
    public void newDrugService_authoriseUser_addSameDrugTwice_drugsCountIsOne_batchIsTwo() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        drugInventoryServices.addDrug(request);

        AddDrugRequest requestTwo = new AddDrugRequest();

        requestTwo.setUserName("Doc McStuffins");
        requestTwo.setDrugName("Agbo Jedi");
        requestTwo.setBrand("Praise Cooks");
        requestTwo.setExpiryDate(YearMonth.of(2031, Month.JULY));
        requestTwo.setQuantity(30);
        requestTwo.setPrice(new BigDecimal("1500"));

        drugInventoryServices.addDrug(requestTwo);

        assertEquals(1, drugs.count());
        assertEquals(2, batches.count());
    }

    @Test
    public void newDrugService_authoriseUser_addSameDrugTwice_drugsCountIsOne_batchIsOne_drugQuantityIncreases() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        drugInventoryServices.addDrug(request);
        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(request);
        assertEquals(1, drugs.count());
        assertEquals(1, batches.count());
        assertEquals(60, addDrugResponse.getQuantity());
    }

    @Test
    public void newDrugService_authoriseUser_addDifferentDrug_drugsCountIsTwo_batchIsTwo() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(request);
        assertEquals(30, addDrugResponse.getQuantity());

        AddDrugRequest requestTwo = new AddDrugRequest();

        requestTwo.setUserName("Doc McStuffins");
        requestTwo.setDrugName("Ogogoro");
        requestTwo.setBrand("KaiKai");
        requestTwo.setExpiryDate(YearMonth.of(2028, Month.JULY));
        requestTwo.setQuantity(20);
        requestTwo.setPrice(new BigDecimal("7800"));

        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(requestTwo);

        assertEquals(2, drugs.count());
        assertEquals(2, batches.count());
        assertEquals(20, addDrugResponseTwo.getQuantity());
    }

    @Test
    public void newDrugService_authoriseDifferentUser_addSameDrugTwiceSameExpiryDate_drugsCountIs1_batchIsOne_quantityIncreased() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(request);
        assertEquals(30, addDrugResponse.getQuantity());

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setUserName("Kobe");
        registerUserRequest.setFullName("Kobe Nwankwo");
        registerUserRequest.setPassword("password123");
        authService.register(registerUserRequest);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password123");
        loginUserRequest.setUserName("Kobe");

        authService.login(loginUserRequest);

        AddDrugRequest requestTwo = new AddDrugRequest();
        requestTwo.setUserName("Kobe");
        requestTwo.setDrugName("Agbo Jedi");
        requestTwo.setBrand("Praise Cooks");
        requestTwo.setExpiryDate(YearMonth.of(2030, Month.JULY));
        requestTwo.setQuantity(30);
        requestTwo.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(requestTwo);

        assertEquals(1, drugs.count());
        assertEquals(1, batches.count());
        assertEquals(60, addDrugResponseTwo.getQuantity());
    }


    @Test
    public void newDrugService_authoriseUser_addNewDrug_quantityLesserThanZero_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(0);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_priceIsNull_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(null);

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugDateHasExpired_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Anti Aging");
        request.setBrand("Cognito Inc. Illuminati");
        request.setExpiryDate(YearMonth.of(2025, Month.JULY ));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugExpiredException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_YearIsNull_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(null);
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugBrandIsNull_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand(null);
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugNameIsNull_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName(null);
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_PriceIsZeroOrNegative_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("-1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugNameIsEmpty_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("doc McStuffins");
        request.setDrugName("");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugNameIsBlank_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("doc McStuffins");
        request.setDrugName("    ");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugBrandIsBlank_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("doc McStuFfins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("   ");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addNewDrug_DrugBrandIsEmpty_throwException() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("doc McStuFfins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.addDrug(request));
    }

    @Test
    public void newDrugService_authoriseUser_addSameDrug_differentExpiryDate_throwException(){
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(request);
        assertEquals(30, addDrugResponse.getQuantity());

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setUserName("Kobe");
        registerUserRequest.setFullName("Kobe Nwankwo");
        registerUserRequest.setPassword("password123");
        authService.register(registerUserRequest);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password123");
        loginUserRequest.setUserName("Kobe");

        authService.login(loginUserRequest);

        AddDrugRequest requestTwo = new AddDrugRequest();
        requestTwo.setUserName("Kobe");
        requestTwo.setDrugName("Agbo Jedi");
        requestTwo.setBrand("Praise Cooks");
        requestTwo.setExpiryDate(YearMonth.of(2027, Month.JULY));
        requestTwo.setQuantity(20);
        requestTwo.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(requestTwo);

        assertEquals(1, drugs.count());
        assertEquals(2, batches.count());
        assertEquals(50, addDrugResponseTwo.getQuantity());
    }

    @Test
    public void newDrugService_authoriseTwoUser_addSameDrug_DrugNameIsNotCaseSensitive_drugCountIsOne_batchIsOne() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(request);
        assertEquals(30, addDrugResponse.getQuantity());

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setUserName("Kobe");
        registerUserRequest.setFullName("Kobe Nwankwo");
        registerUserRequest.setPassword("password123");
        authService.register(registerUserRequest);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password123");
        loginUserRequest.setUserName("Kobe");

        authService.login(loginUserRequest);

        AddDrugRequest requestTwo = new AddDrugRequest();
        requestTwo.setUserName("Kobe");
        requestTwo.setDrugName("AgBo JeDi");
        requestTwo.setBrand("Praise Cooks");
        requestTwo.setExpiryDate(YearMonth.of(2030, Month.JULY));
        requestTwo.setQuantity(20);
        requestTwo.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(requestTwo);

        assertEquals(1, drugs.count());
        assertEquals(1, batches.count());
        assertEquals(50, addDrugResponseTwo.getQuantity());
    }

    @Test
    public void newDrugService_authoriseTwoUser_addSameDrug_DrugBrandIsNotCaseSensitive_drugCountIsOne_batchIsOne() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(request);
        assertEquals(30, addDrugResponse.getQuantity());

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setUserName("Kobe");
        registerUserRequest.setFullName("Kobe Nwankwo");
        registerUserRequest.setPassword("password123");
        authService.register(registerUserRequest);

        LoginUserRequest loginUserRequest = new LoginUserRequest();
        loginUserRequest.setPassword("password123");
        loginUserRequest.setUserName("Kobe");

        authService.login(loginUserRequest);

        AddDrugRequest requestTwo = new AddDrugRequest();
        requestTwo.setUserName("Kobe");
        requestTwo.setDrugName("AgBo JeDi");
        requestTwo.setBrand("PraISE CooKS");
        requestTwo.setExpiryDate(YearMonth.of(2030, Month.JULY));
        requestTwo.setQuantity(20);
        requestTwo.setPrice(new BigDecimal("1500"));

        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(requestTwo);

        assertEquals(1, drugs.count());
        assertEquals(1, batches.count());
        assertEquals(50, addDrugResponseTwo.getQuantity());
    }
//Update Drug Section
    @Test
    public void newDrugService_authoriseUser_addDrug_UpdateDrugName_drugsCountIsOne_batchIsOne_quantityIsUpdated() {
        registerAndLogin();
        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc McStuffins");
        addDrugRequest.setDrugName("Agbo Jeku je");
        addDrugRequest.setBrand("Praise Cooks");
        addDrugRequest.setQuantity(10);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand("Agbo Jeku je", "Praise Cooks");

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setId(savedDrug.getDrugID());
        updateDrugRequest.setDrugName("Ogogoro");
        updateDrugRequest.setBrand("Praise Native Remedies");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        UpdateDrugResponse updateDrugResponse = drugInventoryServices.updateDrug(updateDrugRequest);

        assertEquals(1, drugs.count());
        assertEquals(1, batches.count());
        assertEquals(50, updateDrugResponse.getQuantity());
    }

    @Test
    public void newDrugService_authoriseUser_UpdateDrugName_userNotLoggedIn_ThrowException() {
        registerAndLogin();
        logOut();

        Drug savedDrug = drugs.findByNameAndBrand("Agbo Jeku je", "Praise Cooks");

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Ogogoro");
        updateDrugRequest.setBrand("Praise Native Remedies");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(AuthUserException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugIsAddedToRepository() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Ogogoro");
        updateDrugRequest.setBrand("Praise Native Remedies");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        UpdateDrugResponse updateDrugResponse = drugInventoryServices.updateDrug(updateDrugRequest);

        assertEquals(1, drugs.count());
        assertEquals(0, batches.count());
        assertEquals(50, updateDrugResponse.getQuantity());

    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugNameIsNull_ThrowException() {
        registerAndLogin();

        Drug savedDrug = drugs.findByNameAndBrand("Agbo Jeku je", "Praise Cooks");

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName(null);
        updateDrugRequest.setBrand("Praise Native Remedies");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugBrandIsNull_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand(null);
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugQuantityIsLessThanZero_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(-50);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugQuantityIsEqualsToZero_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(0);
        updateDrugRequest.setPrice(new BigDecimal("500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugPriceIsNull_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(null);
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugPriceIsLessThanZero_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("-1500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugPriceIsZero_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("0"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugNameIsEmpty_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStUffins");
        updateDrugRequest.setDrugName("");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("1500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugNameIsBlank_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStUffins");
        updateDrugRequest.setDrugName("      ");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("1500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugBrandIsEmpty_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStUffins");
        updateDrugRequest.setDrugName("");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("1500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugBrandIsBlank_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("               ");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("1500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2031, Month.JULY));

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugExpiryDateIsNull_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("1500"));
        updateDrugRequest.setExpiryDate(null);

        assertThrows(DrugNotFoundException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }

    @Test
    public void newDrugService_authoriseUser_updateDrug_drugExpiryDateIsDue_ThrowException() {
        registerAndLogin();

        UpdateDrugRequest updateDrugRequest = new UpdateDrugRequest();
        updateDrugRequest.setUserName("Doc McStuffins");
        updateDrugRequest.setDrugName("Agbo Jedi");
        updateDrugRequest.setBrand("Praise Agbo Specials");
        updateDrugRequest.setQuantity(50);
        updateDrugRequest.setPrice(new BigDecimal("1500"));
        updateDrugRequest.setExpiryDate(YearMonth.of(2020, Month.JULY));

        assertThrows(DrugExpiredException.class, ()-> drugInventoryServices.updateDrug(updateDrugRequest));
    }
//    Delete Drug
    @Test
    public void newDrugsService_AuthoriseUser_addDrug_logOut_deleteDrug_throwException() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(50);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, addDrugResponse.getQuantity());
        logOut();

        DeleteDrugRequest deleteDrugRequest = new DeleteDrugRequest();
        deleteDrugRequest.setId(addDrugResponse.getDrugId());


        assertThrows(AuthUserException.class, ()-> drugInventoryServices.deleteDrug(deleteDrugRequest));
    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrug_deleteDrug_drugAndItsBatchesAreDeleted() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(50);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, addDrugResponse.getQuantity());

        DeleteDrugRequest deleteDrugRequest = new DeleteDrugRequest();
        deleteDrugRequest.setUserName("Doc McStuffins");
        deleteDrugRequest.setId(addDrugResponse.getDrugId());

        drugInventoryServices.deleteDrug(deleteDrugRequest);

        assertEquals(0, drugs.count());
        assertEquals(0, batches.count());
        assertNull(drugs.findByNameAndBrand(addDrugResponse.getDrugName(), addDrugResponse.getBrand()));
    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrug_Logout_dispenseDrug_throwException() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(50);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, addDrugResponse.getQuantity());

        logOut();

        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setDrugID(addDrugResponse.getDrugId());
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setQuantity(10);

        assertThrows(AuthUserException.class, ()-> drugInventoryServices.dispenseDrug(dispensedDrugsRequest));
    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrug_register_notLoggedIn_dispenseDrug_throwException() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(50);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
            assertEquals(50, addDrugResponse.getQuantity());

        logOut();

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();

        registerUserRequest.setUserName("Kobe bryant");
        registerUserRequest.setFullName("@kobe");
        registerUserRequest.setPassword("password");

        authService.register(registerUserRequest);

        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Kobe bryant");
        dispensedDrugsRequest.setDrugID(addDrugResponse.getDrugId());
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setQuantity(10);

        assertThrows(AuthUserException.class, ()-> drugInventoryServices.dispenseDrug(dispensedDrugsRequest));
    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrug_dispensedDrug_drugQuantityReduces() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(50);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);


        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc Mcstuffins");
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setDrugID(1L);
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setQuantity(10);

        drugInventoryServices.dispenseDrug(dispensedDrugsRequest);

        assertEquals(40, savedDrug.getQuantity());

    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrugSameDrugDifferentBatches_reduceFromCloseToExpire() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(20);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(20, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        AddDrugRequest addDrugRequestTwo = new AddDrugRequest();
        addDrugRequestTwo.setUserName("Doc Mcstuffins");
        addDrugRequestTwo.setDrugName("Agbo Jedi");
        addDrugRequestTwo.setBrand("Praise Native Remedies");
        addDrugRequestTwo.setQuantity(30);
        addDrugRequestTwo.setPrice(new BigDecimal("1500"));
        addDrugRequestTwo.setExpiryDate(YearMonth.of(2031, Month.JULY));


        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(addDrugRequestTwo);
        assertEquals(2, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, savedDrug.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());

        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc McStuffins");
        dispensedDrugsRequest.setDrugName(addDrugRequestTwo.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequestTwo.getBrand());
        dispensedDrugsRequest.setDrugID(addDrugResponseTwo.getDrugId());
        dispensedDrugsRequest.setDrugName(addDrugRequestTwo.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequestTwo.getBrand());
        dispensedDrugsRequest.setExpiryDate(addDrugRequestTwo.getExpiryDate());
        dispensedDrugsRequest.setQuantity(10);

        drugInventoryServices.dispenseDrug(dispensedDrugsRequest);
        Batch savedBatch = batches.findByDrugIdAndExpiryDate(savedDrug.getDrugID(), savedDrug.getExpiryDate());
        Batch savedBatchTwo = batches.findByDrugIdAndExpiryDate(savedDrug.getDrugID(), YearMonth.of(2031, Month.JULY));

        assertEquals(40, savedDrug.getQuantity());
        assertEquals(30, savedBatchTwo.getQuantityLeft());
        assertEquals(10, savedBatch.getQuantityLeft());
    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrug_dispensedDrug_dispenseDrugQuantityIsGreaterThanDrugQuantity_throwException() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(10);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(10, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc Mcstuffins");
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setDrugID(1L);
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setQuantity(40);

        assertThrows(InsufficentStockException.class, ()-> drugInventoryServices.dispenseDrug(dispensedDrugsRequest));

    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrugSameDrugDifferentBatches_closeBatchToExpireIsLessThanTheDispenseQuantity() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(20);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(20, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        AddDrugRequest addDrugRequestTwo = new AddDrugRequest();
        addDrugRequestTwo.setUserName("Doc Mcstuffins");
        addDrugRequestTwo.setDrugName("Agbo Jedi");
        addDrugRequestTwo.setBrand("Praise Native Remedies");
        addDrugRequestTwo.setQuantity(30);
        addDrugRequestTwo.setPrice(new BigDecimal("1500"));
        addDrugRequestTwo.setExpiryDate(YearMonth.of(2031, Month.JULY));


        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(addDrugRequestTwo);
        assertEquals(2, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, savedDrug.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());

        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc McStuffins");
        dispensedDrugsRequest.setDrugName(savedDrug.getDrugName());
        dispensedDrugsRequest.setBrand(savedDrug.getBrand());
        dispensedDrugsRequest.setDrugID(addDrugResponseTwo.getDrugId());
        dispensedDrugsRequest.setDrugName(savedDrug.getDrugName());
        dispensedDrugsRequest.setBrand(savedDrug.getBrand());
        dispensedDrugsRequest.setExpiryDate(savedDrug.getExpiryDate());
        dispensedDrugsRequest.setQuantity(40);

        drugInventoryServices.dispenseDrug(dispensedDrugsRequest);
        savedDrug = drugs.findByNameAndBrand(savedDrug.getDrugName(), savedDrug.getBrand());
        Batch savedBatch = batches.findByDrugIdAndExpiryDate(savedDrug.getDrugID(), savedDrug.getExpiryDate());
        Batch savedBatchTwo = batches.findByDrugIdAndExpiryDate(savedDrug.getDrugID(), YearMonth.of(2031, Month.JULY));

        assertEquals(10, savedDrug.getQuantity());
        assertEquals(10, savedBatchTwo.getQuantityLeft());
        assertNull(savedBatch);
    }


    @Test
    public void newDrugsService_AuthoriseUser_addDrug_dispensedDrug_dispenseDrugQuantityEqualToZero_throwException() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(10);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(10, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc Mcstuffins");
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setDrugID(1L);
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setQuantity(0);

        assertThrows(InsufficentStockException.class, ()-> drugInventoryServices.dispenseDrug(dispensedDrugsRequest));

    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrug_dispensedDrug_dispenseDrugQuantityLessThanZero_throwException() {
        registerAndLogin();

        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(10);
        addDrugRequest.setPrice(new BigDecimal("1500"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(10, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc Mcstuffins");
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setDrugID(1L);
        dispensedDrugsRequest.setDrugName(addDrugRequest.getDrugName());
        dispensedDrugsRequest.setBrand(addDrugRequest.getBrand());
        dispensedDrugsRequest.setQuantity(-40);

        assertThrows(InsufficentStockException.class, ()-> drugInventoryServices.dispenseDrug(dispensedDrugsRequest));

    }

    @Test
    public void newDrugsService_AuthoriseUser_addDrugSameDrugDifferentBatches_batchWithTheHighestPriceIsTheDrugSellingPrice() {
        registerAndLogin();
        AddDrugRequest addDrugRequest = new AddDrugRequest();
        addDrugRequest.setUserName("Doc Mcstuffins");
        addDrugRequest.setDrugName("Agbo Jedi");
        addDrugRequest.setBrand("Praise Native Remedies");
        addDrugRequest.setQuantity(20);
        addDrugRequest.setPrice(new BigDecimal("1700"));
        addDrugRequest.setExpiryDate(YearMonth.of(2030, Month.JULY));

        AddDrugResponse addDrugResponse = drugInventoryServices.addDrug(addDrugRequest);

        Drug savedDrug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        assertEquals(1, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(20, addDrugResponse.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());


        AddDrugRequest addDrugRequestTwo = new AddDrugRequest();
        addDrugRequestTwo.setUserName("Doc Mcstuffins");
        addDrugRequestTwo.setDrugName("Agbo Jedi");
        addDrugRequestTwo.setBrand("Praise Native Remedies");
        addDrugRequestTwo.setQuantity(30);
        addDrugRequestTwo.setPrice(new BigDecimal("2000"));
        addDrugRequestTwo.setExpiryDate(YearMonth.of(2031, Month.JULY));


        AddDrugResponse addDrugResponseTwo = drugInventoryServices.addDrug(addDrugRequestTwo);
        assertEquals(2, batches.count());
        assertEquals(1, drugs.count());
        assertEquals(50, savedDrug.getQuantity());
        assertEquals(addDrugRequest.getDrugName(), savedDrug.getDrugName());

        DispensedDrugsRequest dispensedDrugsRequest = new DispensedDrugsRequest();
        dispensedDrugsRequest.setUserName("Doc McStuffins");
        dispensedDrugsRequest.setDrugName(savedDrug.getDrugName());
        dispensedDrugsRequest.setBrand(savedDrug.getBrand());
        dispensedDrugsRequest.setDrugID(addDrugResponseTwo.getDrugId());
        dispensedDrugsRequest.setDrugName(savedDrug.getDrugName());
        dispensedDrugsRequest.setBrand(savedDrug.getBrand());
        dispensedDrugsRequest.setExpiryDate(savedDrug.getExpiryDate());
        dispensedDrugsRequest.setQuantity(40);

        drugInventoryServices.dispenseDrug(dispensedDrugsRequest);
        savedDrug = drugs.findByNameAndBrand(savedDrug.getDrugName(), savedDrug.getBrand());
        Batch savedBatch = batches.findByDrugIdAndExpiryDate(savedDrug.getDrugID(), savedDrug.getExpiryDate());
        Batch savedBatchTwo = batches.findByDrugIdAndExpiryDate(savedDrug.getDrugID(), YearMonth.of(2031, Month.JULY));

        assertEquals(10, savedDrug.getQuantity());
        assertEquals(10, savedBatchTwo.getQuantityLeft());
        assertNull(savedBatch);

        assertEquals(new BigDecimal("2000"), savedDrug.getPrice());

    }

    @Test
    public void newDrugService_authoriseUser_addDifferentDrug_drugsCountIsTwo_batchIsTwo_drugBatchCountIsTwo_deleteDrug() {
        registerAndLogin();
        AddDrugRequest request = new AddDrugRequest();

        request.setUserName("Doc McStuffins");
        request.setDrugName("Agbo Jedi");
        request.setBrand("Praise Cooks");
        request.setExpiryDate(YearMonth.of(2030, Month.JULY));
        request.setQuantity(30);
        request.setPrice(new BigDecimal("1500"));

        drugInventoryServices.addDrug(request);

        AddDrugRequest requestTwo = new AddDrugRequest();

        requestTwo.setUserName("Doc McStuffins");
        requestTwo.setDrugName("Agbo Jedi");
        requestTwo.setBrand("Praise Cooks");
        requestTwo.setExpiryDate(YearMonth.of(2031, Month.JULY));
        requestTwo.setQuantity(30);
        requestTwo.setPrice(new BigDecimal("1500"));

        drugInventoryServices.addDrug(requestTwo);

        Drug savedDrug = drugs.findByNameAndBrand("Agbo Jedi","Praise Cooks" );

        assertEquals(1, drugs.count());
        assertEquals(2, batches.count());
        assertEquals(2, savedDrug.getBatchCount());
    }




}