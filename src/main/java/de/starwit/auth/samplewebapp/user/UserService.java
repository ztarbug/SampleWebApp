package de.starwit.auth.samplewebapp.user;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    private final Map<UUID, User> users = new ConcurrentHashMap<>();

    public List<User> findAll() {
        return users.values().stream()
                .sorted(Comparator.comparing(User::id))
                .toList();
    }

    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(users.get(id));
    }

    public User create(UserRequest request) {
        User user = new User(UUID.randomUUID(), request.firstname(), request.lastname(), request.birthday());
        users.put(user.id(), user);
        return user;
    }

    public Optional<User> update(UUID id, UserRequest request) {
        return Optional.ofNullable(users.computeIfPresent(
                id,
                (key, existing) -> new User(id, request.firstname(), request.lastname(), request.birthday())));
    }

    public boolean delete(UUID id) {
        return users.remove(id) != null;
    }
}
