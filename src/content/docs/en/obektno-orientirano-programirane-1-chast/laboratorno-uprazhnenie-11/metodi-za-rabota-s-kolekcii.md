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

```java title="ListSearchDemo.java"
import java.util.ArrayList;
import java.util.List;

public class ListSearchDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Ana", "Ivan", "Ana", "Maria"));
        System.out.println("Contains Ana: " + names.contains("Ana"));
        System.out.println("First Ana: " + names.indexOf("Ana"));
        System.out.println("Last Ana: " + names.lastIndexOf("Ana"));
        System.out.println("Missing: " + names.indexOf("Petar"));

        names.add(1, "Boris");
        String oldName = names.set(0, "Anna");
        System.out.println("Replaced: " + oldName);
        System.out.println("Names: " + names);

        List<Integer> numbers = new ArrayList<>(List.of(10, 20, 10, 30));
        System.out.println("Removed by index: " + numbers.remove(1));
        System.out.println("Removed by value: " + numbers.remove(Integer.valueOf(10)));
        System.out.println("Numbers: " + numbers);
        System.out.println("Empty search: " + new ArrayList<String>().indexOf("Ana"));
    }
}
```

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

```java title="BookEqualityDemo.java"
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class BookEqualityDemo {
    private static final class Book {
        private final String isbn;
        private final String title;

        Book(String isbn, String title) {
            this.isbn = Objects.requireNonNull(isbn);
            this.title = Objects.requireNonNull(title);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Book)) return false;
            Book book = (Book) other;
            return isbn.equals(book.isbn);
        }

        @Override
        public int hashCode() {
            return isbn.hashCode();
        }

        @Override
        public String toString() {
            return isbn + ": " + title;
        }
    }

    public static void main(String[] args) {
        Book first = new Book("978-1", "Java Basics");
        Book sameIsbn = new Book("978-1", "Java Basics, revised title");
        List<Book> books = new ArrayList<>(List.of(first, new Book("978-2", "Collections"), sameIsbn));
        Book query = new Book("978-1", "Search key");

        System.out.println("Same reference: " + (first == query));
        System.out.println("Equal ISBN: " + first.equals(query));
        System.out.println("Contains: " + books.contains(query));
        System.out.println("First: " + books.indexOf(query));
        System.out.println("Last: " + books.lastIndexOf(query));
        System.out.println("Frequency: " + Collections.frequency(books, query));
        System.out.println("Unique ISBNs: " + new HashSet<>(books).size());
    }
}
```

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

```java title="BinarySearchDemo.java"
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BinarySearchDemo {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(40, 20, 10, 30, 20));
        Collections.sort(numbers);
        System.out.println("Sorted: " + numbers);
        System.out.println("Found 30: " + Collections.binarySearch(numbers, 30));

        int result = Collections.binarySearch(numbers, 25);
        System.out.println("Missing 25: " + result);
        if (result < 0) {
            int insertionPoint = -result - 1;
            System.out.println("Insertion point: " + insertionPoint);
            numbers.add(insertionPoint, 25);
        }
        System.out.println("After insertion: " + numbers);
        System.out.println("Empty search: " + Collections.binarySearch(new ArrayList<Integer>(), 25));

        List<String> words = new ArrayList<>(List.of("banana", "fig", "pear"));
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        words.sort(byLength);
        int position = Collections.binarySearch(words, "kiwi", byLength);
        System.out.println("Words: " + words);
        System.out.println("Same length as kiwi: " + words.get(position));
        System.out.println("Contains kiwi: " + words.contains("kiwi"));
    }
}
```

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

```java title="CollectionAlgorithmsDemo.java"
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class CollectionAlgorithmsDemo {
    public static void main(String[] args) {
        List<Integer> values = new ArrayList<>(List.of(30, 10, 20, 20));
        System.out.println("Min: " + Collections.min(values));
        System.out.println("Max: " + Collections.max(values));
        System.out.println("Frequency of 20: " + Collections.frequency(values, 20));
        System.out.println("Frequency of 99: " + Collections.frequency(values, 99));

        Collections.reverse(values);
        System.out.println("Reversed: " + values);
        Collections.swap(values, 0, 3);
        System.out.println("Swapped: " + values);

        List<Integer> before = new ArrayList<>(values);
        Collections.shuffle(values, new Random(7));
        List<Integer> sortedBefore = new ArrayList<>(before);
        List<Integer> sortedAfter = new ArrayList<>(values);
        Collections.sort(sortedBefore);
        Collections.sort(sortedAfter);
        System.out.println("Shuffle preserves elements: " + sortedBefore.equals(sortedAfter));

        List<String> words = List.of("pear", "fig", "banana");
        System.out.println("Longest: " + Collections.max(words, Comparator.comparingInt(String::length)));
        List<Integer> empty = new ArrayList<>();
        System.out.println("Empty minimum: " + (empty.isEmpty() ? "none" : Collections.min(empty)));
    }
}
```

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

```java title="BulkUpdateDemo.java"
import java.util.ArrayList;
import java.util.List;

public class BulkUpdateDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of(" Ana ", "", "  ", "Ivan", " Ana "));
        boolean removed = names.removeIf(String::isBlank);
        names.replaceAll(String::trim);
        System.out.println("Removed blanks: " + removed);
        System.out.println("Cleaned: " + names);

        names.removeIf(name -> name.length() < 4);
        System.out.println("At least 4 characters: " + names);
        System.out.println("Removed again: " + names.removeIf(String::isBlank));

        List<String> empty = new ArrayList<>();
        empty.replaceAll(String::trim);
        System.out.println("Empty removal: " + empty.removeIf(String::isBlank));
    }
}
```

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

```java title="SubListDemo.java"
import java.util.ArrayList;
import java.util.List;

public class SubListDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Ana", "Boris", "Vera", "Dana"));
        List<String> view = names.subList(1, 3);
        List<String> copy = new ArrayList<>(view);
        System.out.println("View: " + view);

        view.set(0, "Bob");
        System.out.println("Original after set: " + names);
        System.out.println("Copy: " + copy);

        view.clear();
        System.out.println("Original after clear: " + names);
        System.out.println("Copy after clear: " + copy);
        System.out.println("Empty range: " + names.subList(1, 1));
    }
}
```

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

```java title="ListExtrasDemo.java"
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class ListExtrasDemo {
    public static void main(String[] args) {
        List<String> fixed = List.of("Ana", "Ivan");
        List<String> editable = new ArrayList<>(fixed);
        List<String> snapshot = List.copyOf(editable);
        editable.set(0, "Maria");
        System.out.println("Original: " + fixed);
        System.out.println("Snapshot: " + snapshot);

        ListIterator<String> iterator = editable.listIterator();
        while (iterator.hasNext()) {
            if (iterator.next().equals("Ivan")) {
                iterator.set("Ivo");
            }
        }
        iterator.add("Georgi");
        List<String> backwards = new ArrayList<>();
        while (iterator.hasPrevious()) {
            backwards.add(iterator.previous());
        }
        System.out.println("Edited: " + editable);
        System.out.println("Backwards: " + backwards);
    }
}
```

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
