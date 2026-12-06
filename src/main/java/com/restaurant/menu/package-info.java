/**
 * The menu and its items.
 * <p>
 * {@link com.restaurant.menu.MenuItem} is the abstract base of
 * {@link com.restaurant.menu.Food}, {@link com.restaurant.menu.Drink} and
 * {@link com.restaurant.menu.Dessert}; its {@code getPrice()} is a <b>Template Method</b>
 * where each subtype adds its own extra charge. {@link com.restaurant.menu.MenuItemFactory}
 * (<b>Factory</b>) creates the right subtype and gives it a unique id.
 * {@link com.restaurant.menu.Menu} stores the items and knows which ones are available.
 */
package com.restaurant.menu;
