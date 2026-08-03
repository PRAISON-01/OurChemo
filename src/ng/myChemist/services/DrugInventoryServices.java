package ng.myChemist.services;

import ng.myChemist.dtos.requests.AddDrugRequest;
import ng.myChemist.dtos.requests.DeleteDrugRequest;
import ng.myChemist.dtos.requests.DispensedDrugsRequest;
import ng.myChemist.dtos.requests.UpdateDrugRequest;
import ng.myChemist.dtos.responses.AddDrugResponse;
import ng.myChemist.dtos.responses.DeleteDrugResponse;
import ng.myChemist.dtos.responses.DispensedDrugsResponse;
import ng.myChemist.dtos.responses.UpdateDrugResponse;

public interface DrugInventoryServices {
    AddDrugResponse addDrug(AddDrugRequest addDrugRequest);
    UpdateDrugResponse updateDrug(UpdateDrugRequest updateDrugRequest);
    DeleteDrugResponse deleteDrug(DeleteDrugRequest deleteDrugRequest);
    DispensedDrugsResponse dispenseDrug(DispensedDrugsRequest dispenseDrugRequest);
}
