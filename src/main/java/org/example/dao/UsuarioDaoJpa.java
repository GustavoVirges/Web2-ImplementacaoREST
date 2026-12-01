package org.example.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.model.Usuario;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioDaoJpa implements UsuarioDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Usuario insert(Usuario usuario) {
        em.persist(usuario);
        return usuario;
    }

    @Override
    public Usuario update(Usuario usuario) {
        return em.merge(usuario);
    }

    @Override
    public void delete(Usuario usuario) {
        em.remove(em.contains(usuario) ? usuario : em.merge(usuario));
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return Optional.ofNullable(em.find(Usuario.class, id));
    }

    @Override
    public List<Usuario> findAll() {
        return em.createQuery("select u from Usuario u order by u.id", Usuario.class)
                .getResultList();
    }

    @Override
    public Optional<Usuario> findByLogin(String login) {
        return em.createQuery("select u from Usuario u where u.login = :login", Usuario.class)
                .setParameter("login", login)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public boolean existsByLogin(String login, Long ignorarId) {
        Long total = em.createQuery(
                        "select count(u) from Usuario u where lower(u.login) = lower(:login) and u.id <> :ignorarId",
                        Long.class)
                .setParameter("login", login)
                .setParameter("ignorarId", ignorarId)
                .getSingleResult();
        return total > 0;
    }
}
