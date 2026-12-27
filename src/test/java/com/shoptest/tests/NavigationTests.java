package com.shoptest.tests;

import com.shoptest.base.BaseTest;
import com.shoptest.dataproviders.TestData;
import com.shoptest.utilities.Checks;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public final class NavigationTests extends BaseTest {
    @Test(description = "N01 Return to a clean login form after logout",
            groups = {"navigation", "regression", "functional", "positive", "smoke", "sanity"})
    public void logout() {
        var form = shop().menu().logout();
        assertEquals(form.path(), "/");
        assertEquals(form.username(), "");
        assertFalse(form.hasError());
    }

    @Test(description = "N02 Expose logout and reset actions when opening the drawer",
            groups = {"navigation", "regression", "functional", "positive"})
    public void openMenu() {
        var menu = shop().menu();
        assertTrue(menu.isOpen());
        assertEquals(menu.resetLabel(), "Reset App State");
    }

    @Test(description = "N03 Dismiss the drawer without leaving the current product",
            groups = {"navigation", "regression", "functional", "positive"})
    public void closeMenu() {
        var details = shop().details(LIGHT);
        var menu = details.menu();
        menu.close();
        assertFalse(menu.isOpen());
        assertEquals(details.name(), LIGHT);
    }

    @Test(description = "N04 Clear a populated basket through Reset App State",
            groups = {"navigation", "regression", "functional", "positive", "sanity"})
    public void resetState() {
        var page = shop().add(BOLT, RED);
        var menu = page.menu();
        menu.reset();
        menu.close();
        assertFalse(page.hasBadge());
        assertTrue(page.cart().names().isEmpty());
    }

    @Test(description = "N05 Use All Items from the cart without losing the selection",
            groups = {"navigation", "regression", "functional", "positive"})
    public void allItems() {
        var page = cart(LIGHT).menu().allItems();
        Checks.sameItems(page.names(), TestData.names());
        assertEquals(page.action(LIGHT), "Remove");
    }

    @Test(description = "N06 Require login for a direct inventory visit",
            groups = {"navigation", "regression", "functional", "negative"})
    public void anonymousAccess() {
        var form = open("inventory.html");
        assertEquals(form.path(), "/");
        assertEquals(form.error(), "Epic sadface: You can only access '/inventory.html' when you are logged in.");
    }

    @Test(description = "N07 Block a saved inventory URL after logout",
            groups = {"navigation", "regression", "functional", "negative"})
    public void expiredSession() {
        var page = shop();
        String savedPath = page.path().substring(1);
        page.menu().logout();
        var form = open(savedPath);
        assertEquals(form.error(), "Epic sadface: You can only access '/inventory.html' when you are logged in.");
        assertEquals(form.path(), "/");
    }

    @Test(description = "N08 Keep an authenticated catalog and its selection on reload",
            groups = {"navigation", "regression", "functional", "positive"})
    public void sessionRefresh() {
        var page = shop().add(BAG).refresh();
        assertEquals(page.title(), "Products");
        assertEquals(page.action(BAG), "Remove");
        assertEquals(page.badge(), 1);
    }
}
