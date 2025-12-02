package com.api.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.api.entity.Student;

@Repository
public class StudentDao {

	@Autowired
	private SessionFactory factory;

	public List<Student> getAllStudentsById(List<Long> studentIds) {
		Session session = null;
		List<Student> students = null;
		try {
			session = factory.openSession();
			students = session.byMultipleIds(Student.class).multiLoad(studentIds);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (session != null) {
				session.close();
			}
		}
		return students;
	}

	public List<Student> getAllStudents() {
		Session session = null;
		List<Student> list = null;
		try {
			session = factory.openSession();
			// Replaces Criteria API
			list = session.createQuery("from Student", Student.class).getResultList();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (session != null) {
				session.close();
			}
		}
		return list;
	}

	public Student createStudent(Student student) {
		Session session = null;
		Transaction transaction = null;
		Student s = null;
		try {
			session = factory.openSession();
			transaction = session.beginTransaction();

			session.persist(student); // persist is preferred in Hibernate 6

			transaction.commit();
			s = student;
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
		return s;
	}

	public Student getStudentsById(long id) {
		Session session = null;
		Student student = null;
		try {
			session = factory.openSession();
			student = session.get(Student.class, id);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (session != null) {
				session.close();
			}
		}
		return student;
	}

	public Student updateStudent(Student studentDetails) {
		Session session = null;
		Transaction transaction = null;
		Student s = null;
		try {
			session = factory.openSession();
			transaction = session.beginTransaction();

			session.merge(studentDetails); // merge is safer for detached entities

			transaction.commit();
			s = studentDetails;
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
		return s;
	}

	public String deleteStudent(long id) {
		Session session = null;
		Transaction transaction = null;
		String msg = null;
		try {
			session = factory.openSession();
			transaction = session.beginTransaction();

			Student student = session.get(Student.class, id);

			if (student != null) {
				session.remove(student);
				transaction.commit();
				msg = "Deleted !!";
			} else {
				msg = "Not Exists !!";
				if (transaction != null) {
					transaction.rollback();
				}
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
		return msg;
	}
}
