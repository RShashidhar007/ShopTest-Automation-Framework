package com.shoptest.base;

import com.shoptest.dataproviders.TestData;
import com.shoptest.drivers.DriverFactory;
import com.shoptest.pages.CartPage;
import com.shoptest.pages.CheckoutInformationPage;
import com.shoptest.pages.CheckoutOverviewPage;
import com.shoptest.pages.InventoryPage;
import com.shoptest.pages.LoginPage;
import com.shoptest.reporting.Steps;
import org.testng.ITestContext;
import org.testng.Reporter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import static com.shoptest.dataproviders.TestData.STANDARD;
import static com.shoptest.dataproviders.TestData.VALID;

public abstract class BaseTest {
    protected static final String BAG = TestData.name("backpack");
    protected static final String LIGHT = TestData.name("light");
    protected static final String BOLT = TestData.name("bolt");
    protected static final String RED = TestData.name("red");
    protected static final String JACKET = TestData.name("jacket");
    protected static final String ONESIE = TestData.name("onesie");

    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestContext context) {
        if (context.getSuite().getAttribute("base") == null) throw new IllegalStateException("Suite did not start");
        DriverFactory.start();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quit();
    }

    protected LoginPage open(String path) {
        String base = Reporter.getCurrentTestResult().getTestContext().getSuite().getAttribute("base").toString();
        Steps.run("Visit /" + path, () -> DriverFactory.get().get(base + path));
        return new LoginPage();
    }

    protected LoginPage loginPage() {
        return open("");
    }

    protected InventoryPage shop() {
        return loginPage().login(STANDARD.username(), STANDARD.password());
    }

    protected CartPage cart(String... names) {
        return shop().add(names).cart();
    }

    protected CheckoutInformationPage information(String... names) {
        return cart(names).checkout();
    }

    protected CheckoutOverviewPage review(CheckoutInformationPage information) {
        return information.proceed(VALID.first(), VALID.last(), VALID.postal());
    }

    protected CheckoutOverviewPage overview(String... names) {
        return review(information(names));
    }
}
