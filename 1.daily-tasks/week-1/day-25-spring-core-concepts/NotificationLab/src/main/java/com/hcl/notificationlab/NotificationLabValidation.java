package com.hcl.notificationlab;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.util.List;

public class NotificationLabValidation {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String testName, boolean condition) {

        if (condition) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.out.println("[FAIL] " + testName);
            failed++;
        }
    }

    public static void main(String[] args) {

        System.out.println("===== NOTIFICATION LAB VALIDATION =====");

        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class)) {

            NotificationService service =
                    context.getBean(NotificationService.class);

            NotificationSender defaultSender =
                    context.getBean(NotificationSender.class);

            NotificationSender smsSender =
                    context.getBean("smsSender", NotificationSender.class);

            NotificationFormatter formatter =
                    context.getBean(NotificationFormatter.class);

            NotificationRepository repository =
                    context.getBean(NotificationRepository.class);

            System.out.println("\n--- Validation Results ---");

            // Test 1: Service bean

            check("NotificationService bean available",
                    service != null);

            // Test 2: Primary bean selection

            check("@Primary selects EmailSender",
                    defaultSender instanceof EmailSender);

            // Test 3: Named bean selection

            check("Named bean selects SmsSender",
                    smsSender instanceof SmsSender);

            // Test 4: Formatter bean

            check("@Bean formatter works correctly",
                    formatter.format("Test").equals(
                            "[JFS-27 IT Helpdesk] Test"));

            // Test 5: Repository initial state

            check("Repository initially empty",
                    repository.findAll().isEmpty());

            // Send two notifications

            service.sendDefaultNotification("Ticket created");
            service.sendSmsNotification("Ticket resolved");

            List<String> history =
                    service.getNotificationHistory();

            // Test 6: Repository record count

            check("Two notifications stored",
                    history.size() == 2);

            // Test 7: Formatted notification history

            check("Notification content is correct",
                    history.equals(List.of(
                            "[JFS-27 IT Helpdesk] Ticket created",
                            "[JFS-27 IT Helpdesk] Ticket resolved"
                    )));

            // Test 8: Singleton scope

            SingletonBean singleton1 =
                    context.getBean(SingletonBean.class);

            SingletonBean singleton2 =
                    context.getBean(SingletonBean.class);

            check("Singleton returns same instance",
                    singleton1 == singleton2);

            // Test 9: Prototype scope

            PrototypeBean prototype1 =
                    context.getBean(PrototypeBean.class);

            PrototypeBean prototype2 =
                    context.getBean(PrototypeBean.class);

            check("Prototype returns different instances",
                    prototype1 != prototype2);

            // Test 10: Lifecycle bean availability

            check("Lifecycle bean available",
                    context.getBean(LifecycleBean.class) != null);
        }

        System.out.println("\n===== FINAL VALIDATION SUMMARY =====");

        System.out.println("Total tests : " + (passed + failed));
        System.out.println("Passed      : " + passed);
        System.out.println("Failed      : " + failed);

        System.out.println("Final result: "
                + (failed == 0 ? "PASS" : "FAIL"));

        if (failed > 0) {
            throw new IllegalStateException("Validation failed");
        }
    }
}