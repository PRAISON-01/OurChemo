package ng.myChemist.data.repositories;

import ng.myChemist.data.models.DispensedDrugs;

public interface DispensedDrugsRepository {
    DispensedDrugs save(DispensedDrugs dispensedDrugs);
    void delete(DispensedDrugs dispensedDrugs);
    void deleteAll();
    long count();
    DispensedDrugs findById(long id);
    void deleteById(long id);
}
