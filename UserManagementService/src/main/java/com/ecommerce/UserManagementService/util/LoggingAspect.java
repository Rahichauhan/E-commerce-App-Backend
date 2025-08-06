package com.ecommerce.UserManagementService.util;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {
    private static final Log logger = LogFactory.getLog(LoggingAspect.class);

   // @AfterThrowing(pointcut = "execution(public com.gl.lms.LibraryManagementSpringBoot.service.ApplicationServiceIMPL." +
   //         "createUserAndLibraryCard(UserAndLibraryCardDTO userAndLibraryCardDTO))",throwing = "exception")
    @AfterThrowing(
            pointcut = "execution(public * com.ecommerce.userManagementService.service.impl.EComUserService.*(..))"
            ,throwing = "exception")
    public void logException(Exception exception){
        String[] arr = exception.getClass().getName().split("\\.");
        logger.error(arr[arr.length-1]+" : "+exception.getMessage());
    }


}
