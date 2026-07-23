package ng.myChemist.data.repositories;

import ng.myChemist.data.models.User;

public interface UserRepository {
    User save(User user);
    void delete(User user);
    void deleteAll();
    long count();
    User findById(int id);

    User findUserName(String userName);

}

