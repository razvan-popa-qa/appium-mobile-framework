package com.automation.mobile.tests;

import com.automation.mobile.base.BaseTest;
import com.automation.mobile.data.TestData.Messages;
import com.automation.mobile.data.TestData.Products;
import com.automation.mobile.screens.CatalogScreen;
import com.automation.mobile.screens.ProductDetailsScreen;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Feature("Catalog") // groups these tests under "Catalog" in Allure's Behaviors view
public class CatalogTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Catalog shows the product list when the app starts")
    @Severity(SeverityLevel.CRITICAL)
    public void catalogShowsProducts() {
        CatalogScreen catalog = new CatalogScreen();

        assertEquals(catalog.getTitle(), Messages.CATALOG_TITLE);
        assertFalse(catalog.getVisibleProductNames().isEmpty(), "Expected at least one product");
        assertTrue(catalog.getVisibleProductNames().contains(Products.BACKPACK));
    }

    @Test(groups = "regression", description = "Product details show the product's name and price")
    public void productDetailsShowNameAndPrice() {
        ProductDetailsScreen details = new CatalogScreen().openProduct(Products.BACKPACK);

        assertEquals(details.getProductName(), Products.BACKPACK);
        assertEquals(details.getPrice(), Products.BACKPACK_PRICE);
    }
}
