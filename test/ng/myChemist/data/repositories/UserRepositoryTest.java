package ng.myChemist.data.repositories;

import ng.myChemist.data.models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserRepositoryTest {
    private UserRepository userRepository;

    @BeforeEach
    public void setUp() {
    userRepository = new UserRepositoryImpl();
    userRepository.deleteAll();
    }

//    @AfterEach
//    public void tearDown() {}
    @Test
    public void newRepoShouldBeAbleToSaveNewUser_CountIsOne() {
        UserRepository userRepository = new UserRepositoryImpl();
        User user = new User();
        userRepository.save(user);
        assertEquals(1, userRepository.count());
    }

    @Test
    public void newUserRepo_FindUserByID_returns_User() {
        UserRepository userRepository = new UserRepositoryImpl();
        User user = new User();
        user = userRepository.save(user);
        assertEquals(1, userRepository.count());

        assertEquals(user, userRepository.findById(user.getId()));
    }


    @Test
    public void updateUser_findUserByid_returns_updatedUser() {
        User user = new User();
        user = userRepository.save(user);
        assertEquals(1, userRepository.count());

        User userTwo = new User();
       userTwo = userRepository.save(userTwo);
        assertEquals(2, userRepository.count());

        userRepository.save(user);
        assertEquals(user, userRepository.findById(user.getId()));
        assertEquals(userTwo, userRepository.findById(userTwo.getId()));
        assertEquals(2, userRepository.count());
    }


    @Test
    public void saveTwoUsers_deleteAll_findUserReturnsNull() {
        UserRepository userRepository = new UserRepositoryImpl();
        User user = new User();
        userRepository.save(user);
        assertEquals(1, userRepository.count());

        User userTwo = new User();
        userRepository.save(userTwo);
        assertEquals(2, userRepository.count());

        userRepository.save(user);
        userRepository.deleteAll();
        assertEquals(null, userRepository.findById(1));
        assertEquals(0, userRepository.count());
    }

    @Test
    public void saveTwoUsers_deleteByID_findUserReturnsNull() {
        UserRepository userRepository = new UserRepositoryImpl();
        User user = new User();
        userRepository.save(user);
        assertEquals(1, userRepository.count());

        int id = user.getId();
        userRepository.delete(user);
        assertEquals(null, userRepository.findById(id));
        assertEquals(0, userRepository.count());
    }

}
