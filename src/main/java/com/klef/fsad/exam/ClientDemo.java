package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ClientDemo {
    public static void main(String[] args) {
        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");

        try (SessionFactory sessionFactory = configuration.buildSessionFactory()) {
            insertPayments(sessionFactory);
            deletePaymentById(sessionFactory, 1);
            listPayments(sessionFactory);
        }
    }

    private static void insertPayments(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
                Payment payment1 = new Payment("John Doe", formatter.parse("2026-05-02"), "COMPLETED", 350.50, "Credit Card");
                Payment payment2 = new Payment("Jane Smith", formatter.parse("2026-05-03"), "PENDING", 120.00, "UPI");
                Payment payment3 = new Payment("Robert Brown", formatter.parse("2026-05-04"), "FAILED", 75.25, "Net Banking");

                session.persist(payment1);
                session.persist(payment2);
                session.persist(payment3);

                transaction.commit();
                System.out.println("Inserted payments:");
                System.out.println(payment1);
                System.out.println(payment2);
                System.out.println(payment3);
            } catch (Exception e) {
                transaction.rollback();
                throw new RuntimeException("Failed to insert payments", e);
            }
        }
    }

    private static void deletePaymentById(SessionFactory sessionFactory, int paymentId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                String hql = "delete from Payment p where p.id = :paymentId";
                Query<?> query = session.createQuery(hql);
                query.setParameter("paymentId", paymentId);
                int deletedCount = query.executeUpdate();
                transaction.commit();
                System.out.println("Deleted records using HQL with named parameter for ID=" + paymentId + ": " + deletedCount);
            } catch (Exception e) {
                transaction.rollback();
                throw new RuntimeException("Failed to delete payment by id", e);
            }
        }
    }

    private static void listPayments(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "from Payment";
            Query<Payment> query = session.createQuery(hql, Payment.class);
            List<Payment> payments = query.list();
            System.out.println("Remaining payments in the database:");
            for (Payment payment : payments) {
                System.out.println(payment);
            }
        }
    }
}
