package my.test.chatroombackend.service.impl;

import lombok.extern.slf4j.Slf4j;
import my.test.chatroombackend.service.IUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
class UserServiceImplTest {

    @Autowired
    private IUserService userService;

    @Test
    void testGetUsernameById(){

        long timeBegin;

        long timeEnd;

        timeBegin = System.currentTimeMillis();

        for (long i = 0L; i < 999L; i++) {

            String username = userService.getUsernameById(i);

            log.info(username);
        }

        timeEnd = System.currentTimeMillis();

        log.info("🍎 间隔时间 {} ms", timeEnd-timeBegin);


    }

}