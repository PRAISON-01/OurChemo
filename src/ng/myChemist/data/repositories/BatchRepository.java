package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Batch;

public interface BatchRepository {
    Batch save(Batch batch);
    void delete(Batch batch);
    void deleteAll();
    long count();
    Batch findById(long id);
    void deleteById(long id);
}
