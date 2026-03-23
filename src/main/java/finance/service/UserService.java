package finance.service;

import finance.exception.UserExceptionHandler;
import finance.model.User;
import finance.repository.AccountRepository;
import finance.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository repository;
    private final AccountRepository accountRepository;

    public UserService(UserRepository repository, AccountRepository accountRepository) {
        this.repository = repository;
        this.accountRepository = accountRepository;
    }

    public List<User> getAll() {
        return repository.findAll();
    }

    public Optional<User> getById(Long id) {
        return repository.findById(id);
    }

    public User create(User user) {
        if (repository.existsByEmail(user.getEmail())) {
            throw new UserExceptionHandler.EmailAlreadyExistsException(user.getEmail());
        }
        return repository.save(user);
    }

    public User update(Long id, User updated) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new UserExceptionHandler.UserNotFoundException(id));
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        return repository.save(existing);
    }

    // Перевіряємо наявність рахунків перед видаленням.
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new UserExceptionHandler.UserNotFoundException(id);
        }
        boolean hasAccounts = !accountRepository.findByUserId(id).isEmpty();
        if (hasAccounts) {
            throw new UserExceptionHandler.UserHasAccountsException(id);
        }
        repository.deleteById(id);
    }
}