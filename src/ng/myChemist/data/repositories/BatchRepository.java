package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Batch;

import java.math.BigDecimal;
import java.time.YearMonth;

public interface BatchRepository {
    Batch save(Batch batch);
    void delete(Batch batch);
    void deleteAll();
    long count();
    Batch findById(long id);
    void deleteById(long id);
    Batch findByDrugIdAndExpiryDate(long id, YearMonth expiryDate);
    void deleteByDrugId(long drugId);
    Batch findBatchWithClosestExpiryDateWithDrugId(long id);
    BigDecimal findHighestPriceInBatches();
}
