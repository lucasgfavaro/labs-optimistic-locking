package com.lgf.locking.optimistic.controllers;

import com.lgf.locking.optimistic.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductOptimisticLockingTest {

    @Autowired
    private EntityManagerFactory emf;

    @Test
    public void testOptimisticVersioning() {
        // Arrange
        EntityManager em1 = emf.createEntityManager();
        EntityManager em2 = emf.createEntityManager();
        Product product = new Product("Product Test", 10);

        // Act
        em1.getTransaction().begin();
        em1.persist(product);
        em1.getTransaction().commit();
        em1.getTransaction().begin();
        Product p1 = em1.find(Product.class, product.getId());

        em2.getTransaction().begin();
        Product p2 = em2.find(Product.class, product.getId());

        p1.setStock(20);
        em1.merge(p1);
        em1.getTransaction().commit();
        em1.close();

        p2.setStock(30);
        em2.merge(p2);

        // Assert
        try {
            assertThrows(OptimisticLockException.class, em2::flush);
        } finally {
            if (em2.getTransaction().isActive()) {
                em2.getTransaction().rollback();
            }
            em2.close();
        }
    }

}

