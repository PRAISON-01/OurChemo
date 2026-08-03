package ng.myChemist.data.repositories;

import ng.myChemist.data.models.DispensedDrugs;

import java.util.ArrayList;
import java.util.List;

public class DispensedDrugsRepositoryImpl implements DispensedDrugsRepository{
    private static List<DispensedDrugs> dispensedDrugList = new ArrayList<>();
    private static long count;
    @Override
    public DispensedDrugs save(DispensedDrugs dispensedDrugs) {
        if(isNew(dispensedDrugs))
            saveNew(dispensedDrugs);
        else updateDispensedDrug(dispensedDrugs);
        return dispensedDrugs;
    }

    private void updateDispensedDrug(DispensedDrugs dispensedDrugs) {
        deleteById(dispensedDrugs.getDrugID());
        dispensedDrugList.add(dispensedDrugs);
    }

    private void saveNew(DispensedDrugs dispensedDrugs) {
        dispensedDrugs.setDrugID(++count);
        dispensedDrugList.add(dispensedDrugs);
    }

    private boolean isNew(DispensedDrugs dispensedDrugs) {
        return dispensedDrugs.getDrugID() == 0;
    }

    @Override
    public void delete(DispensedDrugs dispensedDrugs) {
        dispensedDrugList
                .remove(dispensedDrugs);
        --count;
    }

    @Override
    public void deleteAll() {
        dispensedDrugList
                .clear();
    }

    @Override
    public long count() {
        return dispensedDrugList
                .size();
    }

    @Override
    public DispensedDrugs findById(long id) {
        for(DispensedDrugs dispensedDrugs : dispensedDrugList
        ) {
            if(dispensedDrugs.getDrugID() == id) {
                return dispensedDrugs;
            }
        }
        return null;
    }

    @Override
    public void deleteById(long id) {
       DispensedDrugs dispensedDrugs = null;
       for(var savedDispensedDrugs : dispensedDrugList) {
           if(savedDispensedDrugs.getDrugID() == id){
                dispensedDrugs = savedDispensedDrugs;
                break;
           }
       }

       if(dispensedDrugs != null) {
           dispensedDrugList.remove(dispensedDrugs);
       }
    }

}
