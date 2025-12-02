package com.api.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.api.entity.Subject;

@Repository
public class SubjectDao {

    @Autowired
    private SessionFactory factory;

    public Subject getSubjectById(long subjectId) {
        Session session = null;
        Subject subject = null;
        try {
            session = factory.openSession();
            subject = session.get(Subject.class, subjectId);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return subject;
    }

    public List<Subject> getAllSubjects() {
        Session session = null;
        List<Subject> list = null;
        try {
            session = factory.openSession();
            // Replace Criteria with HQL
            list = session
                    .createQuery("from Subject", Subject.class)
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

    public Subject createSubject(Subject subject) {
        Session session = null;
        Transaction transaction = null;
        Subject sub = null;
        try {
            session = factory.openSession();
            transaction = session.beginTransaction();

            // Check if a subject with same name already exists (replaces Criteria + Restrictions)
            List<Subject> list = session
                    .createQuery("from Subject s where s.name = :name", Subject.class)
                    .setParameter("name", subject.getName())
                    .getResultList();

            if (list.isEmpty()) {
                session.persist(subject);  // preferred in Hibernate 6
                transaction.commit();
                sub = subject;
            } else {
                // Subject already exists – you can decide what to return
                transaction.rollback();
                sub = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (transaction != null) {
                transaction.rollback();
            }
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return sub;
    }

    public Subject updateSubject(Subject subjectDetails) {
        Session session = null;
        Transaction transaction = null;
        Subject sub = null;
        try {
            session = factory.openSession();
            transaction = session.beginTransaction();

            // merge is safer for detached entities
            session.merge(subjectDetails);

            transaction.commit();
            sub = subjectDetails;
        } catch (Exception e) {
            e.printStackTrace();
            if (transaction != null) {
                transaction.rollback();
            }
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return sub;
    }

    public String deleteSubject(long id) {
        Session session = null;
        Transaction transaction = null;
        String msg = null;
        try {
            session = factory.openSession();
            transaction = session.beginTransaction();

            Subject subject = session.get(Subject.class, id);

            if (subject != null) {
                session.remove(subject); // or session.delete(subject);
                transaction.commit();
                msg = "Deleted !!";
            } else {
                msg = "Not Exists !!";
                transaction.rollback();
            }

        } catch (Exception e) {
            e.printStackTrace();
            msg = null;
            if (transaction != null) {
                transaction.rollback();
            }
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return msg;
    }
}
