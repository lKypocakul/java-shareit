package ru.practicum.shareit.item.storage;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryItemStorage implements ItemStorage {
	private final Map<Long, Item> items = new HashMap<>();
	private long nextId = 1;

	@Override
	public Item save(Item item) {
		if (item.getId() == null) {
			item.setId(nextId++);
		}
		items.put(item.getId(), item);
		return item;
	}

	@Override
	public Optional<Item> findById(long id) {
		return Optional.ofNullable(items.get(id));
	}

	@Override
	public List<Item> findByOwnerId(long ownerId) {
		return items.values().stream()
				.filter(i -> i.getOwner().getId().equals(ownerId))
				.toList();
	}

	@Override
	public List<Item> searchAvailable(String text) {
		String query = text.toLowerCase(Locale.ROOT);
		return items.values().stream()
				.filter(i -> Boolean.TRUE.equals(i.getAvailable()))
				.filter(i -> i.getName().toLowerCase(Locale.ROOT).contains(query)
						|| i.getDescription().toLowerCase(Locale.ROOT).contains(query))
				.toList();
	}
}
