package com.construction.utils;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** @formatter:off
 *
 * Generic tree builder
 *
 * How to use:
 *
 * List<Resource> tree = builder.buildTree(
 *         resources,                 // List flat
 *         Resource::getId,           // Getter ID
 *         Resource::getParentId,     // Getter parent
 *         ArrayList::new,            // Tạo danh sách children
 *         Resource::setChildren,     // Gán danh sách children
 *         (parent, child) -> parent.getChildren().add(child) // add vào parent
 * );
 *
 * @formatter:on
 */
public class GenericTreeBuilder<T> {

    /**
     * Transforms a flat list of items into a tree structure.
     * * <p><b>Algorithm:</b> It uses a Hash Map for O(n) performance, mapping IDs to objects
     * and then performing a single pass to link children to their respective parents.</p>
     *
     * @param items           The flat list of items (e.g., from a database result set).
     * @param idGetter        Function to retrieve the unique identifier of an item.
     * @param parentIdGetter  Function to retrieve the parent identifier of an item.
     * @param childrenCreator Supplier to initialize a new collection for children (e.g., ArrayList::new).
     * @param setChildren     Consumer to assign the initialized children list to an item.
     * @param addChild        Consumer logic to add a single child item to its parent.
     * @return A list of root-level nodes (nodes where parentId is null).
     */
    public List<T> buildTree(List<T> items, Function<T, Long> idGetter,
                             Function<T, Long> parentIdGetter, Supplier<List<T>> childrenCreator,
                             BiConsumer<T, List<T>> setChildren, BiConsumer<T, T> addChild) {
        Map<Long, T> map = new HashMap<>();
        List<T> roots = new ArrayList<>();

        // setup children list
        for (T item : items) {
            setChildren.accept(item, childrenCreator.get());
            map.put(idGetter.apply(item), item);
        }

        // build
        for (T item : items) {
            Long parentId = parentIdGetter.apply(item);
            if (parentId == null) {
                roots.add(item);
            } else {
                T parent = map.get(parentId);
                if (parent != null) {
                    addChild.accept(parent, item);
                }
            }
        }

        return roots;
    }

    public List<T> buildSortedTree(List<T> items, Function<T, Long> idGetter,
                                   Function<T, Long> parentIdGetter, Supplier<List<T>> childrenCreator,
                                   BiConsumer<T, List<T>> setChildren, BiConsumer<T, T> addChild,
                                   Function<T, List<T>> getChildren, Comparator<T> comparator) {
        List<T> roots = buildTree(items, idGetter, parentIdGetter, childrenCreator, setChildren, addChild);

        // sort tree
        sortTree(roots, getChildren, comparator);

        return roots;
    }

    private void sortTree(
            List<T> nodes,
            Function<T, List<T>> getChildren,
            Comparator<T> comparator
    ) {

        if (nodes == null || nodes.isEmpty()) {
            return;
        }

        nodes.sort(comparator);

        for (T node : nodes) {
            sortTree(getChildren.apply(node), getChildren, comparator);
        }
    }
}

