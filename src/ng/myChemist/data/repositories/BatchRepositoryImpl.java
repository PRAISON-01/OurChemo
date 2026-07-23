package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Batch;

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
        Batch batch = batchList.get((int) id);
        batchList.remove(batch);
    }
}
