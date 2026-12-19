package com.lzh;

import com.lzh.common.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordAndValidationTest {
    @Test void bcryptRoundTripAndRandomPassword(){String raw="Test1234";String hash=PasswordUtil.hash(raw);assertTrue(PasswordUtil.matches(raw,hash));assertFalse(PasswordUtil.matches("wrong123",hash));String temp=PasswordUtil.randomPassword(18);assertEquals(18,temp.length());assertNotEquals(temp,PasswordUtil.randomPassword(18));}
    @Test void validatesUsernamePasswordEmailAndPhone(){assertDoesNotThrow(()->ValidationUtil.username("student_01"));assertThrows(ServiceException.class,()->ValidationUtil.username("ab"));assertThrows(ServiceException.class,()->ValidationUtil.password("onlyletters"));assertDoesNotThrow(()->ValidationUtil.password("abc12345"));assertEquals("a@b.com",ValidationUtil.optionalEmail("A@B.COM"));assertThrows(ServiceException.class,()->ValidationUtil.optionalEmail("bad"));}
}
