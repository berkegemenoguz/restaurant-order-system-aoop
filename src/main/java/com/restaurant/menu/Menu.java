package com.restaurant.menu;

import com.restaurant.exception.DuplicateMenuItemException;
import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.MenuItemNotFoundException;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The menu of the restaurant. Items keep the order in which they were added.
 * <p>
 * An item can be marked as unavailable for a while (for example when the
 * kitchen runs out of it) without removing it from the menu. New items are
 * available.
 * <p>
 * The menu only stores and finds items (Single Responsibility); creating items
 * is the job of {@link MenuItemFactory}.
 */
public class Menu {

    private final Map<String, MenuItem> items = new LinkedHashMap<>();
    private final Set<String> unavailableIds = new HashSet<>();

    /**
     * Adds an item to the menu.
     *
     * @throws InvalidMenuItemException   if the item is null
     * @throws DuplicateMenuItemException if an item with the same id is already on the menu
     */
    public void addItem(MenuItem item) {
        if (item == null) {
            throw new InvalidMenuItemException("Cannot add a null item to the menu");
        }
        if (items.containsKey(item.getId())) {
            throw new DuplicateMenuItemException("Menu already contains an item with id " + item.getId());
        }
        items.put(item.getId(), item);
    }

    /**
     * Removes the item with the given id from the menu and returns it.
     *
     * @throws MenuItemNotFoundException if there is no item with that id
     */
    public MenuItem removeItem(String id) {
        MenuItem removed = items.remove(id);
        if (removed == null) {
            throw notFound(id);
        }
        unavailableIds.remove(id);
        return removed;
    }

    /**
     * Marks an item as unavailable, so it stays on the menu but cannot be
     * ordered. Marking an unavailable item again changes nothing.
     *
     * @throws MenuItemNotFoundException if there is no item with that id
     */
    public void markUnavailable(String id) {
        findById(id);
        unavailableIds.add(id);
    }

    /**
     * Marks an item as available again. Marking an available item changes nothing.
     *
     * @throws MenuItemNotFoundException if there is no item with that id
     */
    public void markAvailable(String id) {
        findById(id);
        unavailableIds.remove(id);
    }

    /**
     * Returns whether the item with the given id can be ordered now.
     *
     * @throws MenuItemNotFoundException if there is no item with that id
     */
    public boolean isAvailable(String id) {
        findById(id);
        return !unavailableIds.contains(id);
    }

    /**
     * Returns the item with the given id.
     *
     * @throws MenuItemNotFoundException if there is no item with that id
     */
    public MenuItem findById(String id) {
        MenuItem item = items.get(id);
        if (item == null) {
            throw notFound(id);
        }
        return item;
    }

    /**
     * Returns whether an item with the given id is on the menu.
     */
    public boolean contains(String id) {
        return items.containsKey(id);
    }

    /**
     * Returns all items on the menu as a read-only list.
     */
    public List<MenuItem> getItems() {
        return List.copyOf(items.values());
    }

    /**
     * Returns the items that can be ordered now, in menu order, as a read-only list.
     */
    public List<MenuItem> getAvailableItems() {
        return items.values().stream()
                .filter(item -> !unavailableIds.contains(item.getId()))
                .toList();
    }

    /**
     * Returns the items of one category as a read-only list.
     *
     * @throws InvalidMenuItemException if the category is null
     */
    public List<MenuItem> getItemsByCategory(MenuCategory category) {
        if (category == null) {
            throw new InvalidMenuItemException("Menu category must not be null");
        }
        return items.values().stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }

    private static MenuItemNotFoundException notFound(String id) {
        return new MenuItemNotFoundException("No menu item with id " + id);
    }
}
