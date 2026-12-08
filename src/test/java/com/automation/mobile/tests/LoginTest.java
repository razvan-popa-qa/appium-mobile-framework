package com.automation.mobile.tests;

import com.automation.mobile.base.BaseTest;
import com.automation.mobile.data.TestData.Messages;
import com.automation.mobile.data.TestData.Users;
import com.automation.mobile.screens.CatalogScreen;
import com.automation.mobile.screens.LoginScreen;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Login")
public class LoginTest extends BaseTest {

    private LoginScreen loginScreen;

    /**
     * Runs after BaseTest.startApp() (TestNG runs the parent's @BeforeMethod first),
     * so the app is already open: go to the login screen from the menu.
     */
    @BeforeMethod(alwaysRun = true)
    public void openLogin() {
        new CatalogScreen().header.openMenu().goToLogin();
        loginScreen = new LoginScreen();
    }

    @Test(groups = {"smoke", "regression"}, description = "A valid user can log in")
    public void validUserCanLogIn() {
        loginScreen.login(Users.STANDARD, Users.PASSWORD);

        CatalogScreen catalog = new CatalogScreen();
        assertEquals(catalog.getTitle(), Messages.CATALOG_TITLE, "After login the catalog opens");
        assertTrue(catalog.header.openMenu().isLogoutAvailable(), "Menu should offer Log Out once logged in");
    }

    @Test(groups = "regression", description = "A locked-out user sees an error")
    public void lockedOutUserSeesError() {
        loginScreen.login(Users.LOCKED_OUT, Users.PASSWORD);

        assertEquals(loginScreen.getPasswordError(), Messages.LOCKED_OUT);
    }

    @Test(groups = "regression", description = "Username is required")
    public void usernameIsRequired() {
        loginScreen.login("", Users.PASSWORD);

        assertEquals(loginScreen.getUsernameError(), Messages.USERNAME_REQUIRED);
    }
}
