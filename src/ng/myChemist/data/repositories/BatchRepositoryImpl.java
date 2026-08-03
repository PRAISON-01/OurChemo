package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Batch;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BatchRepositoryImpl implements BatchRepository{
    private static List<Batch> batchList = new ArrayList<>();
    private static long count;

    @Override
    public Batch save(Batch batch) {
        if(isNew(batch))
            saveNew(batch);
        else updateDispensedDrug(batch);
        return batch;
    }

    private void updateDispensedDrug(Batch batch) {
        deleteById(batch.getBatchID());
        batchList.add(batch);
    }

    private void saveNew(Batch batch) {
        batch.setBatchID(++count);
        batchList.add(batch);
    }

    private boolean isNew(Batch batch) {
        return batch.getBatchID() == 0;
    }

    @Override
    public void delete(Batch batch) {
        batchList.remove(batch);
        --count;
    }

    @Override
    public void deleteAll() {
        batchList.clear();
        count = 0;
    }

    @Override
    public long count() {
        return batchList.size();
    }

    @Override
    public Batch findById(long id) {
        for(Batch batch : batchList) {
            if(batch.getBatchID() == id) {
                return batch;
            }
        }
        return null;
    }

    @Override
    public void deleteById(long id) {
        Batch batch = null;
        for(var savedBatch : batchList) {
            if(savedBatch.getBatchID() == id) batch = savedBatch;
        }
        if(batch != null) {
            batchList.remove(batch);
        }
    }

    @Override
    public Batch findByDrugIdAndExpiryDate(long drugId, YearMonth expiryDate) {
        for(var batch : batchList) {
            if(batch.getExpiryDate().equals(expiryDate) && batch.getDrugId() == drugId) return batch;
        }
        return null;
    }

    @Override
    public void deleteByDrugId(long drugId) {
        for (int i = 0; i < batchList.size(); i++) {
            Batch savedBatch = batchList.get(i);
            if (savedBatch.getDrugId() == drugId) batchList.remove(savedBatch);
        }
    }
//    private List findAllByDrugID(long id) {
//        for(var batch )
//        return null;
//    }
    @Override
    public Batch findBatchWithClosestExpiryDateWithDrugId(long id) {
        Batch closestToExpire = null;
        for(var savedBatch : batchList) {
            if(savedBatch.getDrugId() == id && savedBatch.getQuantityLeft() > 0) {
                if(closestToExpire == null || savedBatch.getExpiryDate().isBefore(closestToExpire.getExpiryDate())){
                    closestToExpire = savedBatch;
                }
            }
        }
        return closestToExpire;
    }

    @Override
    public BigDecimal findHighestPriceInBatches() {
        BigDecimal currentHighestPrice = new BigDecimal("0");
        for(var savedBatch : batchList) {
            if(savedBatch.getCostPrice().compareTo(currentHighestPrice) > 0 ){
                currentHighestPrice = savedBatch.getCostPrice();
            }
        }
        return currentHighestPrice;
    }

}
