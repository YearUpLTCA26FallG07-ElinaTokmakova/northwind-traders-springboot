package com.pluralsight.northwind_traders_springboot;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

//@Component
public class ConsoleRunner implements CommandLineRunner {

    private ApplicationContext context;

    public ConsoleRunner(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) throws Exception {

        String[] beans = context.getBeanDefinitionNames();

        for(String bean : beans){
            System.out.println(bean);
        }
    }

}
