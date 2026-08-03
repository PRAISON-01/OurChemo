package ng.myChemist.data.repositories;

import ng.myChemist.data.models.Batch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BatchRepositoryTest {

    private BatchRepository batchRepository;

    @BeforeEach
    public void setUp() {
        batchRepository = new BatchRepositoryImpl();
        batchRepository.deleteAll();
    }


    @Test
    public void newRepoShouldBeAbleToSaveNewBatch_CountIsOne() {
        BatchRepository batchRepository = new BatchRepositoryImpl();
        Batch batch = new Batch();
        BatchRepositoryTest.this.batchRepository.save(batch);
        assertEquals(1, BatchRepositoryTest.this.batchRepository.count());
    }

    @Test
    public void newBatchRepo_FindBatchByID_returns_Batch() {
        BatchRepository batchRepository = new BatchRepositoryImpl();
        Batch batch = new Batch();
        BatchRepositoryTest.this.batchRepository.save(batch);
        assertEquals(1, BatchRepositoryTest.this.batchRepository.count());

        assertEquals(batch, BatchRepositoryTest.this.batchRepository.findById(1));
    }


    @Test
    public void updateBatch_findBatchByID_returns_updatedBatch() {
        Batch batch = new Batch();
        batchRepository.save(batch);
        assertEquals(1, batchRepository.count());

        Batch userTwo = new Batch();
        batchRepository.save(userTwo);
        assertEquals(2, batchRepository.count());

        batchRepository.save(batch);
        assertEquals(batch, batchRepository.findById(1));
        assertEquals(2, batchRepository.count());
    }


    @Test
    public void saveTwoBatches_deleteAll_findBatchReturnsNull() {
        BatchRepository batchRepository = new BatchRepositoryImpl();
        Batch batch = new Batch();
        BatchRepositoryTest.this.batchRepository.save(batch);
        assertEquals(1, BatchRepositoryTest.this.batchRepository.count());

        Batch userTwo = new Batch();
        BatchRepositoryTest.this.batchRepository.save(userTwo);
        assertEquals(2, BatchRepositoryTest.this.batchRepository.count());

        BatchRepositoryTest.this.batchRepository.save(batch);
        BatchRepositoryTest.this.batchRepository.deleteAll();
        assertEquals(null, BatchRepositoryTest.this.batchRepository.findById(1));
        assertEquals(0, BatchRepositoryTest.this.batchRepository.count());
    }

    @Test
    public void saveTwoBatches_deleteByID_findBatchReturnsNull() {
        BatchRepository batchRepository = new BatchRepositoryImpl();
        Batch batch = new Batch();
        BatchRepositoryTest.this.batchRepository.save(batch);
        assertEquals(1, BatchRepositoryTest.this.batchRepository.count());

        long id = batch.getDrugId();
        BatchRepositoryTest.this.batchRepository.delete(batch);
        assertEquals(null, BatchRepositoryTest.this.batchRepository.findById(id));
        assertEquals(0, BatchRepositoryTest.this.batchRepository.count());
    }


}
