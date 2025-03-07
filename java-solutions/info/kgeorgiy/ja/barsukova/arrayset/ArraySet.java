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

import static java.util.Comparator.naturalOrder;

public class ArraySet<T> extends AbstractSet<T> implements SortedSet<T> {
    private final List<T> items;
    private final Comparator<? super T> comparator;

    //NOTE -- можно выразить через другие конструкторы через this()
    public ArraySet() {
        this(Collections.unmodifiableList(new ArrayList<>()), null);
    }

    //NOTE -- это касалось всех конструкторов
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
    @Override
    public SortedSet<T> subSet(T fromElement, T toElement) {

        validateBounds(fromElement, toElement);

        int insertIndexFrom = insertIndexSearch(fromElement);
        int insertIndexTo = insertIndexSearch(toElement);
        return new ArraySet<>(items.subList(insertIndexFrom, insertIndexTo), comparator);
    }


    private void validateBounds(T fromElement, T toElement) {
        if (comparator != null) {
            if (comparator.compare(fromElement, toElement) > 0) {
                throw new IllegalArgumentException("fromElement must be less than toElement");
            }
        } else {

            if (Collections.reverseOrder().compare(toElement, fromElement) > 0) {
                throw new IllegalArgumentException("fromElement must be less than toElement");
            }

        }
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
}