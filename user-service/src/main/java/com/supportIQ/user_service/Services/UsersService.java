package com.supportIQ.user_service.Services;

import com.supportIQ.user_service.Dtos.UsersRequest;
import com.supportIQ.user_service.Entities.Users;
import com.supportIQ.user_service.Repositories.UsersRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsersService {
    private final UsersRepo usersRepo;

    public UsersService(UsersRepo usersRepo) {
        this.usersRepo = usersRepo;
    }

    public Users createUsers(UsersRequest userReq) {
        Users user = new Users();
        user.setEmail(userReq.Email());
        user.setPassword(userReq.Password());
        user.setFirstName(userReq.FirstName());
        user.setLastName(userReq.LastName());
        return usersRepo.save(user);
    }

    public Users getUsers(long id){
        Optional<Users> users =  usersRepo.findById(id);

        if(users.isPresent()) {
            return users.get();
        }
        return null;
    }

    public List<Users> getAllUsers(){
        return usersRepo.findAll();
    }

    public Users getCurrentUser(long userId) {
        return usersRepo.findById(userId).orElse(null);
    }

    public Users updateUsers(long id, UsersRequest userReq) {
        Users user = getUsers(id);
        user.setEmail(userReq.Email());
        user.setPassword(userReq.Password());
        user.setFirstName(userReq.FirstName());
        user.setLastName(userReq.LastName());
        return usersRepo.save(user);
    }
}
