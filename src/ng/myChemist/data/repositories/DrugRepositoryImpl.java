package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Drug;

import java.util.ArrayList;
import java.util.List;

public class DrugRepositoryImpl implements DrugRepository{

    private  static List<Drug> drugsList = new ArrayList<>();

    private static int count;

    @Override
    public Drug save(Drug drug) {
        if(isNew(drug)) saveNew(drug);
        else updateDrug(drug);
//        if(drug.getDrugID() == 0) {
//            drug.setDrugID(++count);
//            drugsList.add(drug);
//        }
//        else{
//            for(int counter = 0; counter < drugsList.size(); counter++) {
//                if(drugsList.get(counter).getDrugID() == drug.getDrugID()) {
//                    drugsList.set(counter, drug);
//                    break;
//                }
//            }
//        }
//        return drug;
        return drug;
    }

    private void updateDrug(Drug drug) {
        deleteById(drug.getDrugID());
        drugsList.add(drug);
    }

    private void saveNew(Drug drug) {
        drug.setDrugID(++count);
        drugsList.add(drug);
    }

    private boolean isNew(Drug drug) {
        if (drug.getDrugID() == 0) {
            return true;
        }
        return false;
    }


    @Override
    public void deleteById(long id) {
        Drug drugToDelete = findById(id);
        delete(drugToDelete);
    }

    @Override
    public void delete(Drug drug) {
        drugsList.remove(drug);
    }

    @Override
    public void deleteAll() {
        drugsList.clear();
        count = 0;
    }

    @Override
    public long count() {
        return drugsList.size();
    }

    @Override
    public Drug findById(long id) {
        for(Drug drug : drugsList) {
            if( drug.getDrugID() == id) {
                return drug;
            }
        }
        return null;
    }


    public Drug findByNameAndBrand(String drugName, String drugBrand) {
//        System.out.println("Hola papa");
        for(var drug : drugsList){
//            System.out.println(drug);
            boolean foundDrug = drug.getDrugName().equalsIgnoreCase(drugName) && drug.getBrand().equalsIgnoreCase(drugBrand);
            if(foundDrug) return drug;
        }
        return null;
    }

}
