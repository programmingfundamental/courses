---
title: Tasks
sidebar:
  order: 100
  label: Tasks
taskPage: true
---

## Independent tasks

Use JDK 11 or later. For each task, submit the Java files and a short text file
with the execution commands, test inputs, and actual output. Data may be defined
in `main`; file input is not required. Do not allow `null` elements.
State how empty input is handled.

## Task 1 — Event registrations

Start with `[Mira, Ivan, Mira, Boris, Mira]`. Report whether a given name is
present, its first and last indices, and its occurrence count. Use `contains`,
`indexOf`, `lastIndexOf`, and `Collections.frequency`.

Insert `Elena` at index `1`, replace the first name with `Maria`, and remove
only the first occurrence of `Mira` by value. Print the list after each edit.
For the initial input, `Mira` must have three occurrences spanning indices
`0` through `4`; a missing name must have indices `-1`.
Also test an empty list. Submit the program and the three reports.

## Task 2 — Prices in a sorted list

Use integer prices in cents: `[2500, 1000, 1800, 1800, 3200]`. Implement a method
that sorts a copy, searches for a price with `binarySearch`, and inserts it
at the correct position only if it is absent.

Print the raw search result, the insertion point when absent, and the final
list. Any equal occurrence is valid when the price already exists.
Test independently with the initial input and keys `1800`, `2000`, `500`, and
`4000`, plus an empty list. Leave the original list unchanged.
Submit the method, demonstration, and checks that sorted order is preserved.

## Task 3 — Product catalogue

Create `Product` with immutable `code`, `name`, and `priceInCents` fields.
The code defines equality; the price is a non-negative integer. Implement
`equals` and a consistent `hashCode`. Create at least five products, including
two distinct objects with the same code.

Search using a new object with an existing code, find its first and last
indices, count occurrences, and find the cheapest and most expensive products
with a `Comparator`. Break price ties by code. For an empty catalogue, print
a message without calling `min` or `max`.
Submit the class and reports for an existing code, a missing code, and an empty catalogue.

## Task 4 — Cleaning and shuffling

Start with labels `[" Java ", "", "Collections", "  ", "Java", " OOP "]`.
Remove empty and whitespace-only strings with `removeIf`, then trim surrounding
spaces with `replaceAll`. Four elements must remain, with two occurrences of `Java`.

Apply `reverse`, a first/last `swap`, and `shuffle` to separate copies.
Verify that each copy retains the same elements and duplicate counts.
Skip swapping for empty input; a single-element input stays unchanged.
Submit the program and checks for the normal input, an empty list, and one element.

## Task 5 — A measurement range

Start with `[12, 15, 18, 21, 24, 27]`. Create a view of range `[1, 4)` and
a separate copy of that range. Replace its first value with `16` through
the view, then clear the view.

Show the original and the copy after each operation. The copy must retain
`[15, 18, 21]`; after clearing, the original must contain `[12, 24, 27]`.
Validate bounds before creating the view. Test an empty range and an invalid
range; invalid input must produce a clear message and leave data unchanged.
Submit the code and an explanation of the difference between a view and a copy.

## Task 6 — Additional: editing and reporting

Create a mutable list `[draft, review, done]` and preserve a report using
`List.copyOf`. Use `ListIterator` to replace `review` with `approved` and
insert `archived` after `done`. Traverse the working list backwards with
the same iterator.

The report must stay `[draft, review, done]`; backward traversal must produce
`[archived, done, approved, draft]`. In a separate `try/catch`, demonstrate
what happens when adding an element to the report. Submit the program and output.
