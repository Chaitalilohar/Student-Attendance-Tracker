package com.api.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.api.entity.AttendanceRecord;

@Repository
public class AttendanceRecordDao {

    @Autowired
    private SessionFactory sessionFactory;

    public List<AttendanceRecord> getAllAttendanceRecords() {
        Session session = null;
        try {
            session = sessionFactory.openSession();
            // HQL query to fetch all records
            return session.createQuery("from AttendanceRecord", AttendanceRecord.class)
                          .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null; // or Collections.emptyList()
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    public List<AttendanceRecord> getAllAttendanceRecords(String date, long subjectId) {
        Session session = null;
        try {
            session = sessionFactory.openSession();
            // HQL with parameters instead of old Criteria API
            return session.createQuery(
                    "from AttendanceRecord ar " +
                    "where ar.date = :date and ar.subject.id = :subjectId",
                    AttendanceRecord.class)
                    .setParameter("date", date)
                    .setParameter("subjectId", subjectId)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null; // or Collections.emptyList()
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    public AttendanceRecord saveAttendance(AttendanceRecord attendanceRecord) {
        Session session = null;
        Transaction tx = null;
        try {
            session = sessionFactory.openSession();
            tx = session.beginTransaction();

            // For Hibernate 6, prefer persist / merge over save
            session.persist(attendanceRecord);

            tx.commit();
            return attendanceRecord;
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
}
