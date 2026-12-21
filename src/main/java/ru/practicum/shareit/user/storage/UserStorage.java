package ru.practicum.shareit.user.storage;

import ru.practicum.shareit.user.User;

import java.util.List;
import java.util.Optional;

public interface UserStorage {
	User save(User user);

	Optional<User> findById(long id);

	Optional<User> findByEmail(String email);

	List<User> findAll();

	void deleteById(long id);
}
