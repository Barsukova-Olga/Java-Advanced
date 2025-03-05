package info.kgeorgiy.ja.barsukova.arrayset;

import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class ArraySet<T> extends AbstractSet<T> implements SortedSet<T> {
    private final List<T> items;
    private final Comparator<? super T> comparator;

    //NOTE -- можно выразить через другие конструкторы через this()
    public ArraySet() {
        this.items = Collections.unmodifiableList(new ArrayList<>());
        this.comparator = null;
    }

    public ArraySet(Collection<? extends T> items) {
        this.items = items
                .stream()
                .sorted()
                .distinct()
                .collect(Collectors.toUnmodifiableList());
        this.comparator = comparator();
    }

    public ArraySet(Collection<? extends T> items, Comparator<? super T> comparator) {
        Set<T> treeSet = new TreeSet<>(comparator);
        treeSet.addAll(items);
        this.items = Collections.unmodifiableList(new ArrayList<>(treeSet));
        this.comparator = comparator;
    }

    private ArraySet(List<T> items, Comparator<? super T> comparator) {
        this.items = items;
        this.comparator = comparator;
    }

    @Override
    public Iterator<T> iterator() {
        return items.iterator();
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public Comparator<? super T> comparator() {
        return comparator;
    }

    //NOTE -- плохой дизайн try, можно вынести comparator.compare в отдельную функцию и не копипастить
    //NOTE -- unchecked cast тут не нужен, подумайте про использование Comparator.reversedOrder.reverse() для решения этой проблемы
    @SuppressWarnings("unchecked")
    @Override
    public SortedSet<T> subSet(T fromElement, T toElement) {
        if (comparator != null) {
            if (comparator.compare(fromElement, toElement) > 0) {
                throw new IllegalArgumentException("fromElement must be less than toElement");
            }
        } else {
            try {
                Comparable<T> fromElementComparable = (Comparable<T>) fromElement;
                if (fromElementComparable.compareTo(toElement) > 0) {
                    throw new IllegalArgumentException("fromElement must be less than toElement");
                }
            } catch (ClassCastException ignored) {

            }
        }

        int insertIndexFrom = insertIndexSearch(fromElement);
        int insertIndexTo = insertIndexSearch(toElement);
        return new ArraySet<>(items.subList(insertIndexFrom, insertIndexTo), comparator);
    }

    @Override
    public SortedSet<T> headSet(T toElement) {
        int insertIndex = insertIndexSearch(toElement);
        return new ArraySet<>(items.subList(0, insertIndex), comparator);
    }

    @Override
    public SortedSet<T> tailSet(T fromElement) {
        int insertIndex = insertIndexSearch(fromElement);
        return new ArraySet<>(items.subList(insertIndex, items.size()), comparator);
    }

    @Override
    public T first() {
        return items.getFirst();
    }

    @Override
    public T last() {
        return items.getLast();
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean contains(Object o) {
        T item;
        try {
            item = (T) o;
        } catch (ClassCastException ignored) {
            return false;
        }
        return indexedBinarySearch(item) >= 0;
    }

    private int indexedBinarySearch(T item) {
        return Collections.binarySearch(items, item, comparator);
    }

    private int insertIndexSearch(T item) {
        int insertIndex = indexedBinarySearch(item);
        if (insertIndex < 0) {
            insertIndex = -insertIndex - 1;
        }
        return insertIndex;
    }

    //NOTE -- зачем лишнее
    public static void main(String[] args) {
        ArraySet<Integer> set = new ArraySet<>(List.of(-2077576366, -708491432), Comparator.naturalOrder());
        System.out.println(set.headSet(-2077576366));
    }
}