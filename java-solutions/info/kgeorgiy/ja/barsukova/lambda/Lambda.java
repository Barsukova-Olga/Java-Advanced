package info.kgeorgiy.ja.barsukova.lambda;

import info.kgeorgiy.java.advanced.lambda.EasyLambda;
import info.kgeorgiy.java.advanced.lambda.Trees;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.reducing;

public class Lambda implements EasyLambda {

    @Override
    public <T> Spliterator<T> binaryTreeSpliterator(Trees.Binary<T> tree) {
        return new BinaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Spliterator<T> sizedBinaryTreeSpliterator(Trees.SizedBinary<T> tree) {
        return new BinaryTreeWithSizeSpliterator<>(tree);
    }

    @Override
    public <T> Spliterator<T> naryTreeSpliterator(Trees.Nary<T> tree) {
        return new KAryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> first() {
        return Collectors.reducing((a, b) -> a);
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> last() {
        return Collectors.reducing((a, b) -> b);
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> middle() {
        return Collector.of(
                ArrayList<T>::new,
                List::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                },
                list -> {
                    int size = list.size();
                    if (size == 0) {
                        return Optional.empty();
                    }
                    return Optional.of(list.get(size / 2));
                }
        );
    }

    @Override
    public Collector<CharSequence, ?, String> commonPrefix() {
        return collectingAndThen(
                reducing((CharSequence s1, CharSequence s2) -> {
                    if (s1 == null || s2 == null)
                        return "";

                    int minLength = Math.min(s1.length(), s2.length());
                    int i = 0;
                    while (i < minLength && s1.charAt(i) == s2.charAt(i)) {
                        i++;
                    }

                    return s1.subSequence(0, i);
                }),
                s -> s.map(Objects::toString).orElse("")
        );
    }

    // :NOTE: дублирование кода
    @Override
    public Collector<CharSequence, ?, String> commonSuffix() {
        return collectingAndThen(
                reducing((CharSequence s1, CharSequence s2) -> {
                    if (s1 == null || s2 == null)
                        return "";

                    int minLength = Math.min(s1.length(), s2.length());
                    int i = 0;
                    while (i < minLength && s1.charAt(s1.length() - 1 - i) == s2.charAt(s2.length() - 1 - i)) {
                        i++;
                    }
                    return s1.subSequence(s1.length() - i, s1.length());
                }),
                s -> s.map(Objects::toString).orElse("")
        );
    }

    static class BinaryTreeSpliterator<T> implements Spliterator<T> {
        private final Deque<Trees.Binary<T>> stack = new ArrayDeque<>();

        BinaryTreeSpliterator(Trees.Binary<T> root) {
            if (root != null) stack.push(root);
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            if (action == null) throw new NullPointerException();
            while (!stack.isEmpty()) {
                Trees.Binary<T> node = stack.pop();
                if (node instanceof Trees.Binary.Branch<?>) {
                    Trees.Binary.Branch<T> branch = (Trees.Binary.Branch<T>) node;
                    if (branch.right() != null) stack.push(branch.right());
                    if (branch.left() != null) stack.push(branch.left());
                } else if (node instanceof Trees.Leaf<?>) {
                    action.accept(((Trees.Leaf<T>) node).value());
                    return true;
                }
            }
            return false;
        }

        @Override
        public Spliterator<T> trySplit() {
            if (stack.isEmpty()) {
                return null;
            }
            Trees.Binary<T> node = stack.pop();
            if (node instanceof Trees.Leaf<T> leaf) {
                return new BinaryTreeSpliterator<>(leaf);
            } else if (node instanceof Trees.Binary.Branch<T>(Trees.Binary<T> left, Trees.Binary<T> right)) {
                stack.push(right);
                return new BinaryTreeSpliterator<>(left);
            }
            return null;
        }

        @Override
        public long estimateSize() {
            long size = 0;
            if (!stack.isEmpty()) {
                for (Trees.Binary<T> node : stack) {
                    size += nodeSize(node);
                }
                return size;
            } else {
                return Long.MAX_VALUE;
            }
        }

        private long nodeSize(Trees.Binary<T> node) {
            if (node instanceof Trees.Leaf<?>) {
                return 1;
            } else if (node instanceof Trees.Binary.Branch<?>) {
                Trees.Binary.Branch<T> branch = (Trees.Binary.Branch<T>) node;
                long size = 1;
                if (branch.left() != null) size += nodeSize(branch.left());
                if (branch.right() != null) size += nodeSize(branch.right());
                return size;
            }
            return 0;
        }

        @Override
        public int characteristics() {
            return ORDERED | IMMUTABLE; // SIZED
        }
    }


    static class BinaryTreeWithSizeSpliterator<T> implements Spliterator<T> {
        private final Deque<Trees.SizedBinary<T>> stack = new ArrayDeque<>();
        private int size;

        BinaryTreeWithSizeSpliterator(Trees.SizedBinary<T> root) {
            if (root != null) {
                stack.push(root);
                this.size = root.size();
            } else {
                this.size = 0;
            }
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            if (action == null) throw new NullPointerException();
            while (!stack.isEmpty()) {
                Trees.SizedBinary<T> node = stack.pop();
                if (node instanceof Trees.SizedBinary.Branch<?>) {
                    Trees.SizedBinary.Branch<T> branch = (Trees.SizedBinary.Branch<T>) node;
                    if (branch.right() != null) stack.push(branch.right());
                    if (branch.left() != null) stack.push(branch.left());
                } else if (node instanceof Trees.Leaf<?>) {
                    action.accept(((Trees.Leaf<T>) node).value());
                    size--;
                    return true;
                }
            }
            return false;
        }

        @Override
        public Spliterator<T> trySplit() {
            if (stack.isEmpty()) {
                return null;
            }
            Trees.SizedBinary<T> node = stack.pop();
            if (node instanceof Trees.Leaf<T> leaf) {
                return new BinaryTreeSpliterator<>(leaf);
            } else if (node instanceof Trees.SizedBinary.Branch<T> branch) {
                if (branch.right() != null) stack.push(branch.right());
                size = size / 2;
                return new BinaryTreeWithSizeSpliterator<>(branch.left());
            }
            return null;
        }

        @Override
        public long estimateSize() {
            return size;
        }

        @Override
        public int characteristics() {
            return SIZED | ORDERED | IMMUTABLE | SUBSIZED;
        }
    }


    static class KAryTreeSpliterator<T> implements Spliterator<T> {
        private final Deque<Trees.Nary<T>> stack = new ArrayDeque<>();

        KAryTreeSpliterator(Trees.Nary<T> root) {
            if (root != null) stack.push(root);
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            if (action == null) throw new NullPointerException();
            while (!stack.isEmpty()) {
                Trees.Nary<T> node = stack.pop();
                if (node instanceof Trees.Nary.Node<?>) {
                    Trees.Nary.Node<T> naryNode = (Trees.Nary.Node<T>) node;
                    for (int i = naryNode.children().size() - 1; i >= 0; i--) {
                        stack.push(naryNode.children().get(i));
                    }
                } else if (node instanceof Trees.Leaf<?>) {
                    action.accept(((Trees.Leaf<T>) node).value());
                    return true;
                }
            }
            return false;
        }

        @Override
        public Spliterator<T> trySplit() {
            if (stack.isEmpty()) {
                return null;
            }
            Trees.Nary<T> node = stack.pop();
            if (node instanceof Trees.Nary.Node<?>) {
                Trees.Nary.Node<T> naryNode = (Trees.Nary.Node<T>) node;
                List<Trees.Nary<T>> children = naryNode.children();
                int mid = children.size() / 2;

                if (mid > 0) {
                    List<Trees.Nary<T>> first = children.subList(0, mid);
                    List<Trees.Nary<T>> other = children.subList(mid, children.size());

                    stack.push(new Trees.Nary.Node<>(other));
                    return new KAryTreeSpliterator<>(new Trees.Nary.Node<>(first));
                }
            }
            return null;
        }

        @Override
        public long estimateSize() {
            long size = 0;
            if (!stack.isEmpty()) {
                for (Trees.Nary<T> node : stack) {
                    size += nodeSize(node);
                }
                return size;
            } else {
                return Long.MAX_VALUE;
            }
        }

        private long nodeSize(Trees.Nary<T> node) {
            if (node instanceof Trees.Leaf<?>) {
                return 1;
            } else if (node instanceof Trees.Nary.Node<?>) {
                Trees.Nary.Node<T> naryNode = (Trees.Nary.Node<T>) node;
                long size = 1;
                for (Trees.Nary<T> child : naryNode.children()) {
                    size += nodeSize(child);
                }
                return size;
            }
            return 0;
        }

        @Override
        public int characteristics() {
            return ORDERED | IMMUTABLE;
        }
    }
}
