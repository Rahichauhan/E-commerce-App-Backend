package com.ecommerce.UserManagementService;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
       UserTestsSuccess.class,
       UserTestsFailure.class
})
class UserManagementServiceApplicationTests {

}
