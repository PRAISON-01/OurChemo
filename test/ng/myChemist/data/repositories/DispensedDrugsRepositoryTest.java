package ng.myChemist.data.repositories;

import ng.myChemist.data.models.DispensedDrugs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DispensedDrugsRepositoryTest {
    private DispensedDrugsRepository dispensedDrugsRepository;

    @BeforeEach
    public void setUp() {
        dispensedDrugsRepository = new DispensedDrugsRepositoryImpl();
        dispensedDrugsRepository.deleteAll();
    }

    @Test
    public void newRepoShouldBeAbleToSaveNewDispensedDrugs_CountIsOne() {
        DispensedDrugs user = new DispensedDrugs();
        dispensedDrugsRepository.save(user);
        assertEquals(1, dispensedDrugsRepository.count());
    }

    @Test
    public void newDispensedDrugsRepo_FindDispensedDrugsByID_returns_DispensedDrugs() {
        DispensedDrugs dispensedDrugs = new DispensedDrugs();
        dispensedDrugs = dispensedDrugsRepository.save(dispensedDrugs);
        assertEquals(1, dispensedDrugsRepository.count());

        assertEquals(dispensedDrugs, dispensedDrugsRepository.findById(dispensedDrugs.getDrugID()));
    }


    @Test
    public void updateDispensedDrugs_findDispensedDrugsByid_returns_updatedDispensedDrugs() {
        DispensedDrugs user = new DispensedDrugs();
        dispensedDrugsRepository.save(user);
        assertEquals(1, dispensedDrugsRepository.count());

        DispensedDrugs userTwo = new DispensedDrugs();
        dispensedDrugsRepository.save(userTwo);
        assertEquals(2, dispensedDrugsRepository.count());

        dispensedDrugsRepository.save(user);
        assertEquals(user, dispensedDrugsRepository.findById(1));
        assertEquals(2, dispensedDrugsRepository.count());
    }


    @Test
    public void saveTwoDispensedDrugs_deleteAll_findDispensedDrugsReturnsNull() {
        DispensedDrugs user = new DispensedDrugs();
        dispensedDrugsRepository.save(user);
        assertEquals(1, dispensedDrugsRepository.count());

        DispensedDrugs userTwo = new DispensedDrugs();
        dispensedDrugsRepository.save(userTwo);
        assertEquals(2, dispensedDrugsRepository.count());

        dispensedDrugsRepository.save(user);
        dispensedDrugsRepository.deleteAll();
        assertEquals(null, dispensedDrugsRepository.findById(1));
        assertEquals(0, dispensedDrugsRepository.count());
    }

    @Test
    public void saveTwoDispensedDrugs_deleteByID_findDispensedDrugsReturnsNull() {
        DispensedDrugs user = new DispensedDrugs();
        dispensedDrugsRepository.save(user);
        assertEquals(1, dispensedDrugsRepository.count());

        long id = user.getDrugID();
        dispensedDrugsRepository.delete(user);
        assertEquals(null, dispensedDrugsRepository.findById(id));
        assertEquals(0, dispensedDrugsRepository.count());
    }

}
