package com.example.repo;

import com.example.model.Book;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.io.Serializable;
import java.util.List;

@Named
@ApplicationScoped
public class BookRepository implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("demoPU");

    private EntityManager em() {
        return emf.createEntityManager();
    }

    public List<Book> findAll() {
        EntityManager em = em();
        try {
            return em.createQuery("SELECT b FROM Book b ORDER BY b.id DESC", Book.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Book find(Long id) {
        EntityManager em = em();
        try {
            return em.find(Book.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Book book) {
        EntityManager em = em();
        var tx = em.getTransaction();
        try {
            tx.begin();
            if (book.getId() == null) {
                em.persist(book);
            } else {
                em.merge(book);
            }
            tx.commit();
            System.out.println("✅ Saved: " + book);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = em();
        var tx = em.getTransaction();
        try {
            tx.begin();
            Book managed = em.find(Book.class, id);
            if (managed != null) {
                em.remove(managed);
                System.out.println("🗑️ Deleted: Book #" + id);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void destroy() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}