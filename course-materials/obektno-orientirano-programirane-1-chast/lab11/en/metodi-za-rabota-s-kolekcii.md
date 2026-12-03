---
title: Methods for working with collections
sidebar:
  order: 1
---

## Theory

The `Collection` and `List` interfaces describe operations on an individual
collection, such as `names.contains("Ana")`. The `Collections` class provides
static utility methods, such as `Collections.frequency(names, "Ana")`.
Distinguish the interface `Collection` from the utility class `Collections`.

The examples require **JDK 11 or later**, because they use `String.isBlank()`.
All input data is defined in the programs; keyboard input is not required.
Save each example in a file named after its public class, compile it with
`javac ClassName.java`, and run it with `java ClassName`.
The example lists contain no `null` elements.

### Searching by value and editing by index

| Method | Result and action |
| --- | --- |
| `contains(value)` | `true` if an equal element exists; otherwise `false`. |
| `indexOf(value)` | Index of the first occurrence; `-1` if absent. |
| `lastIndexOf(value)` | Index of the last occurrence; `-1` if absent. |
| `add(index, value)` | Inserts an element and shifts later elements right; returns `void`. |
| `set(index, value)` | Replaces an element without resizing; returns the previous value. |
| `remove(index)` | Removes by index and returns the removed value. |
| `remove(Object value)` | Removes the first equal occurrence; returns whether an element was removed. |

Indices start at zero. For `get`, `set`, and `remove(index)`, the valid range
is `0` through `size() - 1`; `add(index, value)` also accepts `size()`.
An invalid index causes `IndexOutOfBoundsException`.
On an empty list, `contains` returns `false` and both index searches return `-1`.

For `List<Integer>`, `remove(1)` selects the `int` overload and removes the
element at index `1`. To remove the number `1`, use
`remove(Integer.valueOf(1))`. Insertion and removal change the indices of
subsequent elements. `Set` does not provide indexed access.

### Object equality

In `ArrayList`, `contains`, `indexOf`, `lastIndexOf`, and `remove(Object)` use
logical equality through `equals`. For objects, `==` checks whether two
references point to the same object. The inherited `Object.equals` also
compares identity unless the class overrides it.

If books are identified by ISBN, two different objects with the same ISBN can
be equal despite having different titles. Override `hashCode` as well: equal
objects must have equal hash codes to work correctly in `HashSet` or as
`HashMap` keys. Do not change equality fields while an object is stored in
a hash collection. The example makes ISBN `final`.

### Sorting and binary search

`Collections.binarySearch(list, key)` searches a list already sorted by
natural order. `Collections.binarySearch(list, key, comparator)` requires
the list to be sorted with the same `Comparator`.
Results on an unsorted list are undefined.

- A match produces an index `>= 0`.
- A missing key produces `-(insertionPoint) - 1`.
- Recover the insertion point with `-result - 1`, only when `result < 0`.
- With equal elements, any matching occurrence may be returned.
- An empty list produces `-1`, corresponding to insertion at index `0`.

In `[10, 20, 20, 30, 40]`, the insertion point for `25` is `3`, so the search
returns `-4`. Checking only `result == -1` does not detect every missing key.
The returned index refers to the current sorted list.

Binary search uses `compareTo` or a `Comparator`; `ArrayList.contains` and
`indexOf` use `equals`. If strings are compared only by length, `"pear"` and
`"kiwi"` are equivalent to the comparator but are not equal strings.
Choose a comparison rule that matches the purpose of the search.

For `ArrayList`, linear search takes `O(n)` and binary search on an already
sorted list takes `O(log n)`. Sorting has an additional cost outside the
search itself. For `LinkedList`, navigating to elements may take linear
time even though the number of comparisons is logarithmic.

### Utility algorithms in Collections

| Method | Use |
| --- | --- |
| `min(collection)`, `max(collection)` | Smallest or largest element by natural order. |
| `min(collection, comparator)`, `max(collection, comparator)` | Extreme value under a chosen comparison rule. |
| `frequency(collection, value)` | Number of occurrences according to `equals`; `0` if absent. |
| `reverse(list)` | Reverses the current order in place. |
| `shuffle(list)` | Randomly rearranges elements in place. |
| `swap(list, i, j)` | Exchanges elements at two valid indices. |

`min` and `max` throw `NoSuchElementException` for an empty collection. Check
`isEmpty()` when empty input is allowed. `reverse` reverses the existing
sequence without sorting it. `shuffle` preserves elements and duplicate
counts; the resulting order can even equal the original order.

### Removing and transforming with lambdas

`removeIf(predicate)` removes every element for which the condition is `true`
and returns whether anything was removed. The condition is a `Predicate<T>`:
a function from an element to `boolean`, such as `name -> name.length() < 4`.

`List.replaceAll(operator)` replaces each element with the operation's result.
The operator is a `UnaryOperator<T>`: its input and result have the same type.
For example, `names.replaceAll(String::trim)` removes surrounding spaces from
each string. The list size stays unchanged and the method returns `void`.

Both methods update the existing collection. An empty mutable list remains
empty. Avoid removing directly from a list inside an ordinary enhanced `for`
loop; use `removeIf` or an appropriate call to `Iterator.remove()`.

### Sublist views and copies

`list.subList(from, to)` includes `from` and excludes `to`. Bounds must satisfy
`0 <= from <= to <= size()`; `from == to` selects an empty range.
The result is a **view** backed by the original list. `view.set(...)` changes
the original, and `view.clear()` removes that range from it.

`new ArrayList<>(view)` creates a separate list. Inserting, replacing, and
removing elements in the copy does not change the original list's structure.
This is a shallow copy: mutable element objects may still be shared.

While using the view, avoid structural changes made directly to the original
list. After such a change, the old view's behaviour is undefined and often
results in `ConcurrentModificationException`. Create a new view when needed.

## Worked examples

### Worked example 1 — Participants and duplicates

A participant occurs more than once in a list of names. Find the first and
last occurrence, insert a participant, and correct a name. Use a separate
integer list to compare the two `remove` overloads.

<!-- example: ListSearchDemo.java -->

Verification:

```bash
javac ListSearchDemo.java
java ListSearchDemo
```

Expected output:

```text
Contains Ana: true
First Ana: 0
Last Ana: 2
Missing: -1
Replaced: Ana
Names: [Anna, Boris, Ivan, Ana, Maria]
Removed by index: 20
Removed by value: true
Numbers: [10, 30]
Empty search: -1
```

`add` increases the size; `set` returns the replaced name. Removal by value
deletes only the first `10`, leaving the other occurrence.

### Worked example 2 — Finding a book by ISBN

A catalogue contains separate objects for a book with the same ISBN. Searching
should recognise them as equal by ISBN despite different references and
titles. The example's `Book` class is independent of other labs.

<!-- example: BookEqualityDemo.java -->

Compile and run `BookEqualityDemo`. Expected output:

```text
Same reference: false
Equal ISBN: true
Contains: true
First: 0
Last: 2
Frequency: 2
Unique ISBNs: 2
```

The query object was never added, but `contains` finds an equal object.
A consistent `hashCode` also lets `HashSet` eliminate the duplicate.

### Worked example 3 — Search and insertion in a sorted list

Sort the numbers, find `30`, and determine where the missing value `25` should
be inserted to preserve order. Then search for a word by length with a `Comparator`.

<!-- example: BinarySearchDemo.java -->

Compile and run `BinarySearchDemo`. Expected output:

```text
Sorted: [10, 20, 20, 30, 40]
Found 30: 3
Missing 25: -4
Insertion point: 3
After insertion: [10, 20, 20, 25, 30, 40]
Empty search: -1
Words: [fig, pear, banana]
Same length as kiwi: pear
Contains kiwi: false
```

The length comparison finds `pear`, although the value `kiwi` is absent.
This comparator is suitable for length searches, not exact text matching.

### Worked example 4 — Analysis and rearrangement

For measurements `[30, 10, 20, 20]`, find the smallest and largest values,
count occurrences of `20`, and rearrange the list. Verify that shuffling
preserves values and duplicates by comparing sorted copies.

<!-- example: CollectionAlgorithmsDemo.java -->

Compile and run `CollectionAlgorithmsDemo`. Expected output:

```text
Min: 10
Max: 30
Frequency of 20: 2
Frequency of 99: 0
Reversed: [20, 20, 10, 30]
Swapped: [30, 20, 10, 20]
Shuffle preserves elements: true
Longest: banana
Empty minimum: none
```

The fixed random seed makes the demonstration reproducible. Verification
does not depend on a particular permutation or require a changed order.

### Worked example 5 — Cleaning names

Remove empty and whitespace-only strings, trim surrounding spaces, and keep
names with at least four characters. Input contains no `null` values.

<!-- example: BulkUpdateDemo.java -->

Compile and run `BulkUpdateDemo`. Expected output:

```text
Removed blanks: true
Cleaned: [Ana, Ivan, Ana]
At least 4 characters: [Ivan]
Removed again: false
Empty removal: false
```

`String::isBlank` tests a condition; `String::trim` returns replacement text.
Both operations update the original list.

### Worked example 6 — A view of part of a list

Select the two middle participants. Correct a name through the view and remove
the selected range, while preserving a separate copy of the initial two names.

<!-- example: SubListDemo.java -->

Compile and run `SubListDemo`. Expected output:

```text
View: [Boris, Vera]
Original after set: [Ana, Bob, Vera, Dana]
Copy: [Boris, Vera]
Original after clear: [Ana, Dana]
Copy after clear: [Boris, Vera]
Empty range: []
```

Changes through `view` reach the original list. The `copy` list keeps its own
sequence of references.

## Further material — iterators and unmodifiable lists

`listIterator()` supports forward and backward traversal with `hasNext`/`next`
and `hasPrevious`/`previous`. `set` replaces the last returned element; `add`
inserts at the cursor. Make changes during traversal through the iterator
to keep its position consistent with the list.

`List.of(...)` creates a list that disallows insertion, removal, and replacement.
`List.copyOf(collection)` creates such a list from the current elements;
later structural changes to the source do not affect it. Both reject `null`.
They do not freeze the state of element objects. Trying to modify an
unmodifiable list throws `UnsupportedOperationException`.
Use `new ArrayList<>(...)` when changes are required.

### Worked example 7 — A report copy and iterator edits

Preserve the names for a report, then edit the working list through an iterator
and traverse it backwards. The report must retain the initial names.

<!-- example: ListExtrasDemo.java -->

Compile and run `ListExtrasDemo`. Expected output:

```text
Original: [Ana, Ivan]
Snapshot: [Ana, Ivan]
Edited: [Maria, Ivo, Georgi]
Backwards: [Georgi, Ivo, Maria]
```

## Reference documentation

- [List — indexed operations, searching, and sublists](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html)
- [Collection — common operations and removeIf](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Collection.html)
- [Collections — binary search and utility algorithms](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Collections.html)
