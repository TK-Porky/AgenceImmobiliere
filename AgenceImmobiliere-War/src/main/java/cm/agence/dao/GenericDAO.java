package cm.agence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

public abstract class GenericDAO<T, ID> {

    @PersistenceContext(unitName = "agencePU")
    protected EntityManager em;

    private final Class<T> clazz;

    protected GenericDAO(Class<T> clazz) {
        this.clazz = clazz;
    }

    @Transactional
    public void save(T entity) {
        em.persist(entity);
    }

    @Transactional
    public T update(T entity) {
        return em.merge(entity);
    }

    @Transactional
    public void delete(ID id) {
        T entity = findById(id);
        if (entity != null) em.remove(entity);
    }

    public T findById(ID id) {
        return em.find(clazz, id);
    }

    public List<T> findAll() {
        String jpql = "SELECT e FROM " + clazz.getSimpleName() + " e";
        return em.createQuery(jpql, clazz).getResultList();
    }
}