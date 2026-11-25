package cat.esliceu.drawing.demo.services;

import cat.esliceu.drawing.demo.models.User;
import cat.esliceu.drawing.demo.repository.UserRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RegisterService {

    private final UserRepo userRepo;

    public RegisterService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    /* Tiene que mirar si existe un usuario con el mismo username */
    /* Crea el usuario */
    public boolean register(String name, String username, String password) {
        boolean exists = userRepo.existsByUserName(username);
        if (!exists) return false;

        User user = new User(-1, name, username, password);
        userRepo.register(user);
        return true;
    }
}