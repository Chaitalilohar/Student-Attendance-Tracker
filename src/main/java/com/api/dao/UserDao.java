package com.api.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.api.entity.User;
import com.api.model.LoginRequest;

@Repository
public class UserDao {

    @Autowired
    private SessionFactory factory;

    // LOGIN
    public User loginUser(LoginRequest request) {
        Session session = null;
        try {
            session = factory.openSession();

            // If username is the PK, this is fine:
            User user = session.get(User.class, request.getUsername());

            if (user != null && user.getPassword().equals(request.getPassword())) {
                return user;
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    // DELETE USER
    public String deleteUserById(String username) {
        Session session = null;
        Transaction tx = null;
        String msg = null;
        try {
            session = factory.openSession();
            tx = session.beginTransaction();

            User user = session.get(User.class, username);
            if (user != null) {
                session.remove(user); 
                tx.commit();
                msg = "deleted";
            } else {
                msg = "not found";
                tx.rollback();
            }

        } catch (Exception e) {
            e.printStackTrace();
            msg = null;
            if (tx != null) {
                tx.rollback();
            }
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return msg;
    }

    // UPDATE USER
    public User updateUser(User user) {
        Session session = null;
        Transaction tx = null;

        try {
            session = factory.openSession();
            tx = session.beginTransaction();

            // merge is safer for detached entities
            session.merge(user);

            tx.commit();
            return user;

        } catch (Exception e) {
            e.printStackTrace();
            if (tx != null) {
                tx.rollback();
            }
            return null;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    // GET ALL USERS
    public List<User> getAllUser() {
        Session session = null;
        List<User> list = null;
        try {
            session = factory.openSession();
            list = session
                    .createQuery("from User", User.class)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return list;
    }

    // GET SINGLE USER BY USERNAME
    public User getUserByName(String username) {
        Session session = null;
        User user = null;
        try {
            session = factory.openSession();
            user = session.get(User.class, username);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (session != null) {
                session.close();
            }
        }
        return user;
    }

    // REGISTER USER
    public User registerUser(User user) {
        Session session = null;
        Transaction tx = null;

        try {
            session = factory.openSession();
            tx = session.beginTransaction();

            User existing = session.get(User.class, user.getUsername());
            if (existing == null) {
                session.persist(user);
                tx.commit();
                return user;
            } else {
                tx.rollback();
                return null; // user already exists
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (tx != null) {
                tx.rollback();
            }
            return null;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    // GET ALL ADMINS
    public List<User> getAllAdmins() {
        Session session = null;
        List<User> list = null;
        try {
            session = factory.openSession();
            list = session
                    .createQuery("from User u where u.role = :role", User.class)
                    .setParameter("role", "admin")
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return list;
    }

    // GET ALL FACULTIES
    public List<User> getAllFaculties() {
        Session session = null;
        List<User> list = null;
        try {
            session = factory.openSession();
            list = session
                    .createQuery("from User u where u.role = :role", User.class)
                    .setParameter("role", "faculty")
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return list;
    }
}
