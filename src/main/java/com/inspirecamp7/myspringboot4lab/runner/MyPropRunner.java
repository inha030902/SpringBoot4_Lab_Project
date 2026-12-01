package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.config.MyEnvironment;
import com.inspirecamp7.myspringboot4lab.properties.MyPropProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MyPropRunner implements ApplicationRunner {
    // 1-4) @Value로 application.properties의 환경변수 Load
    @Value("${myprop.username}")
    private String username;

    @Value("${myprop.port}")
    private int port;

    // 1-5) 사용자 정의 Properties 객체 주입
    @Autowired
    private MyPropProperties properties;

    // 1-6) 프로파일에 따라 ProdConfig 또는 TestConfig가 만든 Bean 주입
    @Autowired
    private MyEnvironment environment;

    private final Logger logger = LoggerFactory.getLogger(MyPropRunner.class);

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 1-8) System.out.println() 대신 logger.debug() / logger.info() 사용
        logger.debug("Logger 구현 클래스명 = {}", logger.getClass().getName());
        logger.debug("@Value myprop.username = {}", username);
        logger.debug("@Value myprop.port = {}", port);

        logger.info("MyPropProperties getUsername() = {}", properties.getUsername());
        logger.info("MyPropProperties getPort() = {}", properties.getPort());
        logger.info("MyEnvironment = {}", environment);
    }
}
