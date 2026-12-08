package com.automation.mobile.screens.components;

import com.automation.mobile.screens.BaseScreen;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/** The side menu that slides in after tapping the menu button. */
public class MenuComponent extends BaseScreen {

    @AndroidFindBy(accessibility = "Login Menu Item")
    private WebElement loginItem;

    @AndroidFindBy(accessibility = "Logout Menu Item")
    @iOSXCUITFindBy(accessibility = "LogOut-menu-item")
    private WebElement logoutItem;

    @Step("Choose 'Log In' in the menu")
    public void goToLogin() {
        tap(loginItem);
    }

    /** The menu offers "Log Out" only to a logged-in user, so this tells us if login worked. */
    public boolean isLogoutAvailable() {
        try {
            return waitForVisible(logoutItem).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(loginItem) || isDisplayedNow(logoutItem);
    }
}
