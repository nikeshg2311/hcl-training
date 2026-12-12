package com.hcl.notificationlab;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class NotificationLabApp {

    public static void main(String[] args) {

        System.out.println("===== NOTIFICATION LAB =====");

        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class)) {

            NotificationService service =
                    context.getBean(NotificationService.class);

            // Primary demonstration

            System.out.println("\n--- @Primary Demonstration ---");

            service.sendDefaultNotification(
                    "Your helpdesk ticket has been created.");

            // Qualifier demonstration

            System.out.println("\n--- @Qualifier Demonstration ---");

            service.sendSmsNotification(
                    "Your helpdesk ticket has been resolved.");

            // Bean and Repository demonstration

System.out.println("\n--- @Bean and @Repository Demonstration ---");

System.out.println("Notification History:");

for (String notification : service.getNotificationHistory()) {
    System.out.println(notification);
}

System.out.println("Total notifications stored: "
        + service.getNotificationHistory().size());

            // Singleton scope demonstration

            System.out.println("\n--- Singleton Scope ---");

            SingletonBean singleton1 =
                    context.getBean(SingletonBean.class);

            SingletonBean singleton2 =
                    context.getBean(SingletonBean.class);

            System.out.println("Singleton Object 1: "
                    + System.identityHashCode(singleton1));

            System.out.println("Singleton Object 2: "
                    + System.identityHashCode(singleton2));

            System.out.println("Same object: "
                    + (singleton1 == singleton2));

            // Prototype scope demonstration

            System.out.println("\n--- Prototype Scope ---");

            PrototypeBean prototype1 =
                    context.getBean(PrototypeBean.class);

            PrototypeBean prototype2 =
                    context.getBean(PrototypeBean.class);

            System.out.println("Prototype Object 1: "
                    + System.identityHashCode(prototype1));

            System.out.println("Prototype Object 2: "
                    + System.identityHashCode(prototype2));

            System.out.println("Same object: "
                    + (prototype1 == prototype2));

            // Bean lifecycle demonstration

            System.out.println("\n--- Bean Lifecycle Demonstration ---");

            LifecycleBean lifecycleBean =
                    context.getBean(LifecycleBean.class);

            lifecycleBean.performTask();

            System.out.println("\nClosing Spring container...");

        }

        System.out.println("\nSpring container closed.");
    }
}