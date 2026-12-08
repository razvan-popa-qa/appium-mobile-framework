package com.automation.mobile.tests;

import com.automation.mobile.base.BaseTest;
import com.automation.mobile.data.TestData.Messages;
import com.automation.mobile.data.TestData.Products;
import com.automation.mobile.screens.CartScreen;
import com.automation.mobile.screens.CatalogScreen;
import com.automation.mobile.screens.ProductDetailsScreen;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Cart")
public class CartTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "A product added from its details screen appears in the cart")
    public void addedProductAppearsInCart() {
        ProductDetailsScreen details = new CatalogScreen().openProduct(Products.BACKPACK);
        details.addToCart();
        assertEquals(details.header.cartCount(), 1, "Cart badge count");

        details.header.openCart();
        CartScreen cart = new CartScreen();

        assertEquals(cart.getTitle(), Messages.CART_TITLE);
        assertEquals(cart.getProductNames(), List.of(Products.BACKPACK));
    }

    @Test(groups = "regression", description = "Quantity chosen on the details screen is added to the cart")
    public void quantityIsAddedToCart() {
        ProductDetailsScreen details = new CatalogScreen().openProduct(Products.BACKPACK);
        details.increaseQuantity();
        assertEquals(details.getQuantity(), 2);

        details.addToCart();

        assertEquals(details.header.cartCount(), 2, "Cart badge count");
    }

    @Test(groups = "regression", description = "Removing the only product empties the cart")
    public void removingProductEmptiesCart() {
        ProductDetailsScreen details = new CatalogScreen().openProduct(Products.BACKPACK);
        details.addToCart();
        details.header.openCart();

        CartScreen cart = new CartScreen().removeFirstProduct();

        assertTrue(cart.isEmpty(), "Cart should show its empty state");
    }
}
