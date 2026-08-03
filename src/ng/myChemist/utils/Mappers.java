package ng.myChemist.utils;

import ng.myChemist.data.models.Batch;
import ng.myChemist.data.models.Drug;
import ng.myChemist.dtos.requests.AddDrugRequest;
import ng.myChemist.dtos.requests.RegisterUserRequest;
import ng.myChemist.dtos.requests.UpdateDrugRequest;
import ng.myChemist.dtos.responses.AddDrugResponse;
import ng.myChemist.dtos.responses.DeleteDrugResponse;
import ng.myChemist.dtos.responses.RegisterUserResponse;
import ng.myChemist.data.models.User;
import ng.myChemist.dtos.responses.UpdateDrugResponse;

public class Mappers {
    public static User mapToRegisterUserRequest(RegisterUserRequest registerUserRequest) {
        User user = new User();
        user.setUserName(registerUserRequest.getUserName().toLowerCase().trim());
        user.setFullName(registerUserRequest.getFullName().toLowerCase().trim());
        user.setPassword(registerUserRequest.getPassword().trim());
        return user;
    }

    public static RegisterUserResponse mapToRegisterUserResponse(User user) {
        RegisterUserResponse response = new RegisterUserResponse();
        response.setUserName(user.getUserName().toLowerCase().trim());
        response.setFullName(user.getFullName().toLowerCase().trim());
        response.setMessage("Registration Completed!!!");
        return response;
    }

    public static Drug mapToAddDrugRequest(AddDrugRequest addDrugRequest) {
        Drug drug = new Drug();

        drug.setDrugName(addDrugRequest.getDrugName().trim());
        drug.setBrand(addDrugRequest.getBrand().trim());
        drug.setDrugID(addDrugRequest.getId());
        drug.setQuantity(addDrugRequest.getQuantity());
        drug.setPrice(addDrugRequest.getPrice());
        drug.setExpiryDate(addDrugRequest.getExpiryDate());
        return drug;
    }

    public static AddDrugResponse mapToAddDrugResponse(Drug drug) {
        AddDrugResponse addDrugResponse = new AddDrugResponse();
        addDrugResponse.setDrugId(drug.getDrugID());
        addDrugResponse.setQuantity(drug.getQuantity());
        addDrugResponse.setMessage("Drug Added successfully!!!");
        return addDrugResponse;
    }

    public static Batch mapToAddBatchRequest(Drug drug, AddDrugRequest addDrugRequest) {
        Batch batch = new Batch();
        batch.setDrugId(drug.getDrugID());
        batch.setExpiryDate(addDrugRequest.getExpiryDate());
        batch.setCostPrice(addDrugRequest.getPrice());
        batch.setQuantityLeft(addDrugRequest.getQuantity());
        return batch;
    }

//    public static AddDrugResponse mapToAddBatchResponse(Drug drug) {
//        AddDrugResponse addDrugResponse = new AddDrugResponse();
//        addDrugResponse.setId(drug.getDrugID());
//        addDrugResponse.setQuantity(drug.getQuantity());
//        addDrugResponse.setMessage("New Drug Batch Added successfully!!!");
//        return addDrugResponse;
//    }

//    public static Batch mapToUpdateBatchRequest(Drug drug, UpdateDrugRequest updateDrugRequest) {
//        Batch batch = new Batch();
//        batch.setDrugId(drug.getDrugID());
//        batch.setExpiryDate(updateDrugRequest.getExpiryDate());
//        batch.setCostPrice(updateDrugRequest.getPrice());
//        batch.setQuantityLeft(updateDrugRequest.getQuantity());
//        return batch;
//    }

    public static Drug mapToUpdateDrugRequest(UpdateDrugRequest updateDrugRequest) {
        Drug drug = new Drug();
        drug.setDrugName(updateDrugRequest.getDrugName());
        drug.setBrand(updateDrugRequest.getBrand());
        drug.setPrice(updateDrugRequest.getPrice());
        drug.setDrugID(updateDrugRequest.getId());
        drug.setQuantity(updateDrugRequest.getQuantity());
        drug.setExpiryDate(updateDrugRequest.getExpiryDate());
        return drug;
    }

    public static UpdateDrugResponse mapToUpdateDrugResponse(Drug drug) {
        UpdateDrugResponse updateDrugResponse = new UpdateDrugResponse();

        updateDrugResponse.setDrugName(drug.getDrugName());
        updateDrugResponse.setBrand(drug.getBrand());
        updateDrugResponse.setId(drug.getDrugID());
        updateDrugResponse.setDrugName(drug.getDrugName());
        updateDrugResponse.setExpiryDate(drug.getExpiryDate());
        updateDrugResponse.setPrice(drug.getPrice());
        updateDrugResponse.setQuantity(drug.getQuantity());
        updateDrugResponse.setMessage("Drug updated successfully!!!");

        return updateDrugResponse;
    }

    public static DeleteDrugResponse mapToDeleteDrugResponse(Drug drug) {
        DeleteDrugResponse deleteDrugResponse = new DeleteDrugResponse();
        deleteDrugResponse.setId(drug.getDrugID());
        deleteDrugResponse.setMessage("Drug Deleted successfully!!!");
        return deleteDrugResponse;
    }

}
