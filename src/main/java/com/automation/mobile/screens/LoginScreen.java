package com.automation.mobile.screens;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/** The login form, reached from the menu or when checking out while logged out. */
public class LoginScreen extends BaseScreen {

    @AndroidFindBy(id = "loginTV")
    private WebElement title;

    @AndroidFindBy(id = "nameET")
    private WebElement usernameField;

    @AndroidFindBy(id = "passwordET")
    private WebElement passwordField;

    @AndroidFindBy(accessibility = "Tap to login with given credentials")
    @iOSXCUITFindBy(accessibility = "Login")
    private WebElement loginButton;

    @AndroidFindBy(id = "nameErrorTV")
    private WebElement usernameError;

    /** The app shows password problems and the "locked out" message here. */
    @AndroidFindBy(id = "passwordErrorTV")
    private WebElement passwordError;

    @Step("Log in as \"{username}\"")
    public void login(String username, String password) {
        type(usernameField, username);
        type(passwordField, password);
        tap(loginButton);
    }

    public String getUsernameError() {
        return textOf(usernameError);
    }

    public String getPasswordError() {
        return textOf(passwordError);
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(title);
    }
}
