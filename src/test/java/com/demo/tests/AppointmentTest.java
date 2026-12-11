package com.demo.tests;

import com.demo.framework.pages.AppointmentPage;
import com.demo.framework.pages.HomePage;
import com.demo.framework.pages.LoginPage;
import com.demo.framework.utils.FrameworkConfig;
import com.demo.framework.utils.StringUtils;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AppointmentTest extends BaseTest {
    @DataProvider(name = "validCredentials")
    public Object[][] validCredentials() {
        return new Object[][]{{FrameworkConfig.getEnvironment()}};
    }

    @Test(dataProvider = "validCredentials",
            description = "Login to CURA and verify the appointment page heading")
    public void shouldOpenAppointmentPageWithValidCredentials(String environment) {
        if (!environment.equalsIgnoreCase(FrameworkConfig.getEnvironment())) {
            throw new IllegalArgumentException("Test environment parameter does not match framework configuration");
        }
        String username = FrameworkConfig.getEnvironmentValue("username");
        String password = FrameworkConfig.getEnvironmentValue("password");

        HomePage homePage = new HomePage(driver()).open(baseUrl);
        Assert.assertTrue(homePage.isLoaded(), StringUtils.HOME_PAGE_NOT_LOADED);

        LoginPage loginPage = homePage.clickMakeAppointment();
        Assert.assertTrue(loginPage.isLoaded(), StringUtils.LOGIN_FORM_NOT_DISPLAYED);

        AppointmentPage appointmentPage = loginPage.login(username, password);
        Assert.assertTrue(appointmentPage.hasAppointmentHeading(), StringUtils.APPOINTMENT_HEADING_NOT_DISPLAYED);
    }
}