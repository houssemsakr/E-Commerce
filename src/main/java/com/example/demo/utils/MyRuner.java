package com.example.demo.utils;


import com.example.demo.models._User;
import com.example.demo.request.RegisterRequest;
import com.example.demo.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor

public class MyRuner implements CommandLineRunner {
    @Autowired
    private UserService userService;


    public void run(String... args) throws Exception {
        RegisterRequest user=new RegisterRequest();
        user.setUserName("ranineline");
        user.setEmail("ranineslimane@gmail.com");
        user.setPassword("0000");
        userService.createAdmin(user);
    }

}
