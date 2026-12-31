package com.lzh;

import com.lzh.common.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordAndValidationTest {
    @Test void bcryptRoundTripAndRandomPassword(){String raw="Test1234";String hash=PasswordUtil.hash(raw);assertTrue(PasswordUtil.matches(raw,hash));assertFalse(PasswordUtil.matches("wrong123",hash));String temp=PasswordUtil.randomPassword(18);assertEquals(18,temp.length());assertNotEquals(temp,PasswordUtil.randomPassword(18));}
    @Test void validatesUsernamePasswordEmailAndPhone(){assertDoesNotThrow(()->ValidationUtil.username("student_01"));assertThrows(ServiceException.class,()->ValidationUtil.username("ab"));assertThrows(ServiceException.class,()->ValidationUtil.password("onlyletters"));assertDoesNotThrow(()->ValidationUtil.password("abc12345"));assertEquals("a@b.com",ValidationUtil.optionalEmail("A@B.COM"));assertThrows(ServiceException.class,()->ValidationUtil.optionalEmail("bad"));}

    @Test void wrappedSqlConstraintIsRecognizedAsContactConflict() throws Exception {
        java.lang.reflect.Method m = Class.forName("com.lzh.service.UserService").getDeclaredMethod("hasConstraintCause", Throwable.class);
        m.setAccessible(true);
        Object svc = Class.forName("com.lzh.service.UserService").getDeclaredConstructor(com.lzh.common.TransactionManager.class, Class.forName("com.lzh.service.OperationLogService")).newInstance(null, null);
        Throwable wrapped = new ServiceException(500, "DATABASE_ERROR", "操作失败，请稍后重试", new java.sql.SQLIntegrityConstraintViolationException("Duplicate entry"));
        assertEquals(Boolean.TRUE, m.invoke(svc, wrapped));
        assertEquals(Boolean.FALSE, m.invoke(svc, new ServiceException(409, "CONFLICT", "业务冲突")));
        assertEquals(Boolean.FALSE, m.invoke(svc, new ServiceException(500, "DATABASE_ERROR", "非唯一约束SQL异常", new java.sql.SQLException("other"))));
    }
}
