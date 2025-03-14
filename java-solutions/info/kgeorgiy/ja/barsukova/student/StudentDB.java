package info.kgeorgiy.ja.barsukova.student;

import info.kgeorgiy.java.advanced.student.GroupName;
import info.kgeorgiy.java.advanced.student.Student;
import info.kgeorgiy.java.advanced.student.StudentQuery;


import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StudentDB implements StudentQuery {
    private static final Comparator<Student> NAME_COMPARATOR =
            Comparator
                    .comparing(Student::firstName)
                    .thenComparing(Student::lastName)
                    .thenComparing(Student::id);


    // :NOTE: вынести функцию которая принимает только Student::firstName

    private <T> List<T> extractData(List<Student> students, Function<Student, T> mapper) {
        return collectTo(mapStudents(makeStream(students), mapper), Collectors.toList());
    }
    @Override
    public List<String> getFirstNames(List<Student> students) {
        return extractData(students, Student::firstName);
    }

    @Override
    public List<String> getLastNames(List<Student> students) {
        return extractData(students, Student::lastName);
    }

    @Override
    public List<GroupName> getGroupNames(List<Student> students) {
        return extractData(students, Student::groupName);
    }

    @Override
    public List<String> getFullNames(List<Student> students) {
        return extractData(students, this::getFullName);

    }

    @Override
    public Set<String> getDistinctFirstNames(List<Student> students) {
        return collectTo(mapStudents(makeStream(students), Student::firstName), Collectors.toCollection(TreeSet::new));
    }

    @Override
    public String getMaxStudentFirstName(List<Student> students) {
        return getMaxStudent(students)
                .map(Student::firstName)
                .orElse("");
    }

    // :NOTE: аналогично
    private List<Student> sortStudents(Collection<Student> students, Comparator<Student> comparator) {
        return collectTo(sortedBy(makeStream(students), comparator), Collectors.toList());
    }
        @Override
    public List<Student> sortStudentsById(Collection<Student> students) {
        return sortStudents(students, Student::compareTo);
    }

    @Override
    public List<Student> sortStudentsByName(Collection<Student> students) {
        return sortStudents(students, NAME_COMPARATOR);    }

    private List<Student> findAndSortStudents(Collection<Student> students, Predicate<Student> predicate) {
        return collectTo(sortedBy(filterBy(makeStream(students), predicate), NAME_COMPARATOR), Collectors.toList());
    }

        @Override
    public List<Student> findStudentsByFirstName(Collection<Student> students, String name) {
        return findAndSortStudents(students, getFirstNamePredicate(name));
     }

    @Override
    public List<Student> findStudentsByLastName(Collection<Student> students, String name) {
        return findAndSortStudents(students, getLastNamePredicate(name));
    }

    @Override
    public List<Student> findStudentsByGroup(Collection<Student> students, GroupName group) {
        return findAndSortStudents(students, getGroupPredicate(group));
    }

    @Override
    public Map<String, String> findStudentNamesByGroup(Collection<Student> students, GroupName group) {
        return collectTo(sortedBy(filterBy(makeStream(students), getGroupPredicate(group)), NAME_COMPARATOR), Collectors.toMap(Student::lastName, Student::firstName, BinaryOperator.minBy(String::compareTo)));
    }

    private String getFullName(Student student) {
        return student.firstName() + " " + student.lastName();
    }

    private Predicate<Student> getFirstNamePredicate(String name) {
        return student -> student.firstName().equals(name);
    }

    private Predicate<Student> getLastNamePredicate(String name) {
        return student -> student.lastName().equals(name);
    }

    private Predicate<Student> getGroupPredicate(GroupName group) {
        return student -> student.groupName().equals(group);
    }


    private Stream<Student> makeStream(Collection<Student> students) {
        return students.stream();
    }

    private <T> Stream<T> mapStudents(Stream<Student> studentStream, Function<Student, T> mapper) {
        return studentStream.map(mapper);
    }

    private <T, R> R collectTo(Stream<T> stream, Collector<T, ?, R> collector) {
        return stream.collect(collector);
    }

    private Stream<Student> sortedBy(Stream<Student> studentStream, Comparator<Student> comp) {
        return studentStream.sorted(comp);
    }

    private Optional<Student> getMaxStudent(List<Student> students) {
        return makeStream(students).max(Student::compareTo);
    }

    private Stream<Student> filterBy(Stream<Student> studentStream, Predicate<Student> filter) {
        return studentStream.filter(filter);
    }
}