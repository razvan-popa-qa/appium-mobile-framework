package com.automation.mobile.screens.components;

import com.automation.mobile.screens.BaseScreen;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/**
 * The bar at the top of the app: menu button, logo, cart icon with item count.
 * It is not a screen of its own, so screens that show it hold one (see CatalogScreen).
 *
 * Locator notes:
 *  - accessibility = the element's "content-desc" on Android / "accessibility id" on iOS.
 *    Preferred, because it exists for accessibility and rarely changes.
 *  - id = the Android resource-id (e.g. "cartTV"); Appium adds the app package in front.
 */
public class HeaderComponent extends BaseScreen {

    @AndroidFindBy(accessibility = "View menu")
    @iOSXCUITFindBy(accessibility = "More-tab-item")
    private WebElement menuButton;

    @AndroidFindBy(accessibility = "View cart")
    @iOSXCUITFindBy(accessibility = "Cart-tab-item")
    private WebElement cartButton;

    /** The small number on the cart icon. Only present when the cart is not empty. */
    @AndroidFindBy(id = "cartTV")
    private WebElement cartBadge;

    @Step("Open the menu")
    public MenuComponent openMenu() {
        tap(menuButton);
        return new MenuComponent();
    }

    @Step("Open the cart")
    public void openCart() {
        tap(cartButton);
    }

    /** Number of items shown on the cart icon, or 0 when the badge is not shown. */
    public int cartCount() {
        return isDisplayedNow(cartBadge) ? Integer.parseInt(cartBadge.getText().trim()) : 0;
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(cartButton);
    }
}
