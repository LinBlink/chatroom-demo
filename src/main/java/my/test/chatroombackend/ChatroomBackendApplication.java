package my.test.chatroombackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("my.test.chatroombackend.mapper")
public class ChatroomBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatroomBackendApplication.class, args);
    }

}
