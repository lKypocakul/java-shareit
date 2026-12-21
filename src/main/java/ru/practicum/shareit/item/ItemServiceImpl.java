package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemStorage;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.storage.UserStorage;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
	private final ItemStorage itemStorage;
	private final UserStorage userStorage;

	@Override
	public ItemDto create(long userId, ItemDto itemDto) {
		User owner = findUserOrThrow(userId);
		Item item = ItemMapper.toItem(itemDto, owner);
		item.setId(null);
		return ItemMapper.toItemDto(itemStorage.save(item));
	}

	@Override
	public ItemDto update(long userId, long itemId, ItemDto itemDto) {
		findUserOrThrow(userId);
		Item item = findItemOrThrow(itemId);
		if (!item.getOwner().getId().equals(userId)) {
			throw new NotFoundException("Вещь с id=" + itemId + " не найдена у пользователя id=" + userId);
		}
		if (itemDto.getName() != null && !itemDto.getName().isBlank()) {
			item.setName(itemDto.getName());
		}
		if (itemDto.getDescription() != null && !itemDto.getDescription().isBlank()) {
			item.setDescription(itemDto.getDescription());
		}
		if (itemDto.getAvailable() != null) {
			item.setAvailable(itemDto.getAvailable());
		}
		return ItemMapper.toItemDto(itemStorage.save(item));
	}

	@Override
	public ItemDto getById(long itemId) {
		return ItemMapper.toItemDto(findItemOrThrow(itemId));
	}

	@Override
	public List<ItemDto> getByOwner(long userId) {
		findUserOrThrow(userId);
		return itemStorage.findByOwnerId(userId).stream().map(ItemMapper::toItemDto).toList();
	}

	@Override
	public List<ItemDto> search(String text) {
		if (text == null || text.isBlank()) {
			return List.of();
		}
		return itemStorage.searchAvailable(text.trim()).stream().map(ItemMapper::toItemDto).toList();
	}

	private User findUserOrThrow(long userId) {
		return userStorage.findById(userId)
				.orElseThrow(() -> new NotFoundException("Пользователь с id=" + userId + " не найден"));
	}

	private Item findItemOrThrow(long itemId) {
		return itemStorage.findById(itemId)
				.orElseThrow(() -> new NotFoundException("Вещь с id=" + itemId + " не найдена"));
	}
}
