package ng.myChemist.services;

import ng.myChemist.data.models.Batch;
import ng.myChemist.data.models.Drug;
import ng.myChemist.data.models.User;
import ng.myChemist.data.repositories.*;
import ng.myChemist.dtos.requests.AddDrugRequest;
import ng.myChemist.dtos.requests.DeleteDrugRequest;
import ng.myChemist.dtos.requests.DispensedDrugsRequest;
import ng.myChemist.dtos.requests.UpdateDrugRequest;
import ng.myChemist.dtos.responses.AddDrugResponse;
import ng.myChemist.dtos.responses.DeleteDrugResponse;
import ng.myChemist.dtos.responses.DispensedDrugsResponse;
import ng.myChemist.dtos.responses.UpdateDrugResponse;
import ng.myChemist.exceptions.AuthUserException;
import ng.myChemist.exceptions.DrugExpiredException;
import ng.myChemist.exceptions.DrugNotFoundException;
import ng.myChemist.exceptions.InsufficentStockException;

import java.math.BigDecimal;
import java.time.YearMonth;

import static ng.myChemist.utils.Mappers.*;

public class DrugInventoryServicesImpl implements DrugInventoryServices{
    private DrugRepository drugs = new DrugRepositoryImpl();
    private UserRepository users = new UserRepositoryImpl();
    private BatchRepository batches = new BatchRepositoryImpl();

    @Override
    public AddDrugResponse addDrug(AddDrugRequest addDrugRequest) {
        validateUserRequest(addDrugRequest.getUserName());

        validateAddDrugData(addDrugRequest);


        if(addDrugRequest.getExpiryDate().isBefore(YearMonth.now())) throw new DrugExpiredException("Drug is expired");
        Drug drug = drugs.findByNameAndBrand(addDrugRequest.getDrugName(), addDrugRequest.getBrand());

        if(drug == null) {
          drug = mapToAddDrugRequest(addDrugRequest);
        }
        else{

            drug.setQuantity(addDrugRequest.getQuantity() + drug.getQuantity());
        }
        drug = drugs.save(drug);

        Batch batch = batches.findByDrugIdAndExpiryDate(drug.getDrugID(), addDrugRequest.getExpiryDate());

        if(batch == null) {
            batch = mapToAddBatchRequest(drug, addDrugRequest);
        }
        else{
            batch.setQuantityLeft(batch.getQuantityLeft() + addDrugRequest.getQuantity());
        }

        drug.addBatch(batch);

        batches.save(batch);
//        System.out.println(drug);

        return mapToAddDrugResponse(drug);
    }

    @Override
    public UpdateDrugResponse updateDrug(UpdateDrugRequest updateDrugRequest){
        validateUserRequest(updateDrugRequest.getUserName());

        validateUpdateDrugData(updateDrugRequest);

        Drug drug = drugs.findById(updateDrugRequest.getId());

        if(drug == null) {
            drug = mapToUpdateDrugRequest(updateDrugRequest);
        }else {
            drug = mapToUpdateDrugRequest(updateDrugRequest);
        }

//        Batch batch = batches.findByExpiryDateAndDrugId(drug.getDrugID(), drug.getExpiryDate());
//
//        if(batch == null) {
//            batch = mapToUpdateBatchRequest(drug, updateDrugRequest);
//        }
//
//        batches.save(batch);

        drug = drugs.save(drug);

        return mapToUpdateDrugResponse(drug);
    }

    @Override
    public DeleteDrugResponse deleteDrug(DeleteDrugRequest deleteDrugRequest) {
        validateUserRequest(deleteDrugRequest.getUserName());

        Drug drug = drugs.findById(deleteDrugRequest.getId());
        batches.deleteByDrugId(drug.getDrugID());
        drugs.delete(drug);

        return mapToDeleteDrugResponse(drug);
    }

    @Override
    public DispensedDrugsResponse dispenseDrug(DispensedDrugsRequest dispenseDrugRequest) {
        validateUserRequest(dispenseDrugRequest.getUserName());
        int totalAmountToDispense = dispenseDrugRequest.getQuantity();
        int drugAmountToDispense = totalAmountToDispense;
        Drug savedDrug = drugs.findByNameAndBrand(dispenseDrugRequest.getDrugName(), dispenseDrugRequest.getBrand());

        if(savedDrug == null) throw new DrugNotFoundException("Drug not found!!!");
        if(savedDrug.getQuantity() < drugAmountToDispense) throw new InsufficentStockException("Insufficient drug balance!!!");
        if(dispenseDrugRequest.getQuantity() <= 0) throw new InsufficentStockException("Invalid quantity to dispense!!!");
        savedDrug.setPrice(batches.findHighestPriceInBatches());
        while(drugAmountToDispense > 0){
            Batch savedBatch = batches.findBatchWithClosestExpiryDateWithDrugId(dispenseDrugRequest.getDrugID());
            if (savedBatch == null ) throw new DrugNotFoundException("Batch Not Found!!!");

            if(savedBatch.getQuantityLeft() <= drugAmountToDispense) {
                drugAmountToDispense = drugAmountToDispense - savedBatch.getQuantityLeft();
                batches.delete(savedBatch);
            }
            else{
                savedBatch.setQuantityLeft(savedBatch.getQuantityLeft() - drugAmountToDispense);
                batches.save(savedBatch);
                drugAmountToDispense = 0;
            }

        }

        savedDrug.setQuantity(savedDrug.getQuantity() - totalAmountToDispense);
        drugs.save(savedDrug);
        return null;
    }

//    Validations
    private void validateUserRequest(String userName) {
    User savedUser = users.findUserName(userName);
    if (savedUser == null)
        throw new AuthUserException("User not registered!!!");
    if (!savedUser.isLoggedIn())
        throw new AuthUserException("User must be logged in!!!");
}

    private void validateAddDrugData(AddDrugRequest addDrugRequest){
        if(addDrugRequest.getQuantity() <= 0 ||
                addDrugRequest.getPrice() == null ||
                addDrugRequest.getPrice().compareTo(new BigDecimal("1")) < 0 ||
                addDrugRequest.getExpiryDate() == null ||
                addDrugRequest.getBrand() == null ||
                addDrugRequest.getBrand().isEmpty() ||
                addDrugRequest.getBrand().isBlank() ||
                addDrugRequest.getDrugName() == null||
                addDrugRequest.getDrugName().isBlank()||
                addDrugRequest.getDrugName().isEmpty()
        ) throw new DrugNotFoundException("Missing/invalid drug data!!!");
    }

    private void validateUpdateDrugData(UpdateDrugRequest updateDrugRequest) {
        if(updateDrugRequest == null ||
                updateDrugRequest.getQuantity() <= 0 ||
                updateDrugRequest.getDrugName() == null ||
                updateDrugRequest.getDrugName().isEmpty() ||
                updateDrugRequest.getDrugName().isBlank() ||
                updateDrugRequest.getPrice() == null ||
                updateDrugRequest.getBrand() == null ||
                updateDrugRequest.getBrand().isEmpty() ||
                updateDrugRequest.getBrand().isBlank() ||
                updateDrugRequest.getExpiryDate() == null
        ) throw new DrugNotFoundException("missing drug data!!!");
        if(updateDrugRequest.getExpiryDate().isBefore(YearMonth.now())) throw new DrugExpiredException("Drug has expired!!!");
        if(updateDrugRequest.getPrice().compareTo(BigDecimal.ZERO) <= 0) throw new DrugNotFoundException("Price can not be Zero and cannot be Negative!!!");
    }


}
