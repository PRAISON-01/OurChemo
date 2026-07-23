package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Drug;

public interface DrugRepository {
    Drug save(Drug drug);
    void delete(Drug drug);
    void deleteAll();
    long count();
    Drug findById(long id);
    void deleteById(long id);
    Drug findByNameAndBrand(String drugName, String drugBrand);
}
