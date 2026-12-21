package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.storage.UserStorage;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	private final UserStorage userStorage;

	@Override
	public UserDto create(UserDto userDto) {
		checkEmailFree(userDto.getEmail(), null);
		User user = UserMapper.toUser(userDto);
		user.setId(null);
		return UserMapper.toUserDto(userStorage.save(user));
	}

	@Override
	public UserDto update(long userId, UserDto userDto) {
		User user = findOrThrow(userId);
		if (userDto.getEmail() != null && !userDto.getEmail().equalsIgnoreCase(user.getEmail())) {
			checkEmailFree(userDto.getEmail(), userId);
			user.setEmail(userDto.getEmail());
		}
		if (userDto.getName() != null && !userDto.getName().isBlank()) {
			user.setName(userDto.getName());
		}
		return UserMapper.toUserDto(userStorage.save(user));
	}

	@Override
	public UserDto getById(long userId) {
		return UserMapper.toUserDto(findOrThrow(userId));
	}

	@Override
	public List<UserDto> getAll() {
		return userStorage.findAll().stream().map(UserMapper::toUserDto).toList();
	}

	@Override
	public void delete(long userId) {
		userStorage.deleteById(userId);
	}

	private User findOrThrow(long userId) {
		return userStorage.findById(userId)
				.orElseThrow(() -> new NotFoundException("Пользователь с id=" + userId + " не найден"));
	}

	private void checkEmailFree(String email, Long selfId) {
		userStorage.findByEmail(email).ifPresent(other -> {
			if (!other.getId().equals(selfId)) {
				throw new ConflictException("Email " + email + " уже используется");
			}
		});
	}
}
