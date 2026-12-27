package com.shoptest.tests;

import com.shoptest.base.BaseTest;
import com.shoptest.dataproviders.TestData;
import org.testng.annotations.Test;

import static com.shoptest.dataproviders.TestData.STANDARD;
import static org.testng.Assert.*;

public final class LoginTests extends BaseTest {
    @Test(description = "L01 Standard user reaches the catalog",
            groups = {"login", "regression", "functional", "positive", "smoke", "sanity"})
    public void standardAccount() {
        var page = shop();
        assertEquals(page.path(), "/inventory.html");
        assertEquals(page.title(), "Products");
    }

    @Test(description = "L02-L08 Reject invalid, missing or locked credentials",
            groups = {"login", "regression", "functional", "negative", "equivalence", "data-driven"},
            dataProvider = "rejectedLogins", dataProviderClass = TestData.class)
    public void rejectInvalidCredentials(TestData.Login row) {
        var form = loginPage().enter(row.username(), row.password()).submit();
        assertEquals(form.error(), row.error(), row.id());
        assertEquals(form.path(), "/");
    }

    @Test(description = "L09 Mask the password during entry",
            groups = {"login", "regression", "functional", "positive"})
    public void maskPassword() {
        var form = loginPage().enter(STANDARD.username(), STANDARD.password());
        assertEquals(form.passwordType(), "password");
        assertEquals(form.username(), STANDARD.username());
    }

    @Test(description = "L10 Dismiss an error without clearing the username",
            groups = {"login", "regression", "functional", "negative", "sanity"})
    public void dismissError() {
        var form = loginPage().enter(STANDARD.username(), "").submit();
        assertEquals(form.error(), "Epic sadface: Password is required");
        form.dismissError();
        assertFalse(form.hasError());
        assertEquals(form.username(), STANDARD.username());
    }

    @Test(description = "L11 Replace the missing username error after supplying a username",
            groups = {"login", "regression", "functional", "negative"})
    public void validationPriority() {
        var form = loginPage().submit();
        assertEquals(form.error(), "Epic sadface: Username is required");
        form.enter(STANDARD.username(), "").submit();
        assertEquals(form.error(), "Epic sadface: Password is required");
    }

    @Test(description = "L12 Sign in after correcting a rejected password",
            groups = {"login", "regression", "functional", "positive", "sanity"})
    public void recoverAfterRejection() {
        var form = loginPage().enter(STANDARD.username(), "invalid").submit();
        assertTrue(form.hasError());
        assertEquals(form.login(STANDARD.username(), STANDARD.password()).title(), "Products");
    }

    @Test(description = "L13 Submit valid credentials with the Enter key",
            groups = {"login", "regression", "functional", "positive"})
    public void keyboardLogin() {
        var inventory = loginPage().enter(STANDARD.username(), STANDARD.password()).pressEnter();
        assertEquals(inventory.path(), "/inventory.html");
    }
}
