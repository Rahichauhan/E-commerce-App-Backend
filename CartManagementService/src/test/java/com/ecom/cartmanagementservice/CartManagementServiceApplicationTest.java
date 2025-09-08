package com.ecom.cartmanagementservice;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
		CartTestsSuccess.class,
		CartTestsFailure.class
})
class CartManagementServiceApplicationTest {


}
