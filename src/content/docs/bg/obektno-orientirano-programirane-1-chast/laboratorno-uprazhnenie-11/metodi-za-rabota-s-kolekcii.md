---
title: Методи за работа с колекции
sidebar:
  order: 1
---

## Теория

Интерфейсите `Collection` и `List` описват операции върху конкретна колекция,
например `names.contains("Ana")`. Класът `Collections` предоставя статични
помощни методи, например `Collections.frequency(names, "Ana")`.
Не смесвайте имената `Collection` и `Collections`.

Примерите използват **JDK 11 или по-нова версия**, заради `String.isBlank()`.
Всички входни данни са зададени в програмите; не се въвеждат от клавиатурата.
Запишете всеки пример във файл със същото име като публичния клас, компилирайте
го с `javac ИмеНаКласа.java` и стартирайте с `java ИмеНаКласа`.
Показаните списъци не съдържат `null`.

### Търсене по стойност и операции по индекс

| Метод | Резултат и действие |
| --- | --- |
| `contains(value)` | `true`, ако съществува равен елемент; иначе `false`. |
| `indexOf(value)` | Индекс на първото срещане; `-1`, ако няма съвпадение. |
| `lastIndexOf(value)` | Индекс на последното срещане; `-1`, ако няма съвпадение. |
| `add(index, value)` | Вмъква елемент и измества следващите надясно; връща `void`. |
| `set(index, value)` | Заменя елемент, без да променя размера; връща предишната стойност. |
| `remove(index)` | Премахва елемент по индекс и връща премахнатата стойност. |
| `remove(Object value)` | Премахва първото равно срещане; връща дали е премахнат елемент. |

Индексите започват от нула. При `get`, `set` и `remove(index)` допустимият индекс
е от `0` до `size() - 1`; при `add(index, value)` може да е и `size()`.
Невалиден индекс води до `IndexOutOfBoundsException`.
За празен списък `contains` връща `false`, а двата метода за индекс — `-1`.

При `List<Integer>` извикването `remove(1)` избира претоварването с `int` и
премахва елемента на индекс `1`. За премахване на числото `1` използвайте
`remove(Integer.valueOf(1))`. След изтриване или вмъкване индексите на следващите
елементи се променят. `Set` няма достъп по индекс.

### Равенство на обекти

При `ArrayList` методите `contains`, `indexOf`, `lastIndexOf` и `remove(Object)`
използват логическо равенство чрез `equals`. `==` при обекти проверява дали
референциите сочат един и същ обект. Наследеното от `Object` поведение на `equals`
също сравнява идентичността, ако класът не го предефинира.

Ако книгите се идентифицират по ISBN, два различни обекта с един ISBN могат да
бъдат равни независимо от заглавието. Предефинирайте и `hashCode`: равните обекти
трябва да имат еднакъв хеш код, за да работят правилно и в `HashSet` или като
ключове в `HashMap`. Полетата, участващи в равенството, не трябва да се променят,
докато обектът е в хеш колекция. В примера ISBN е `final`.

### Сортиране и двоично търсене

`Collections.binarySearch(list, key)` търси в списък, предварително сортиран по
естествения ред. Вариантът `Collections.binarySearch(list, key, comparator)`
изисква списъкът да е сортиран по същия `Comparator`.
Резултатите при несортиран списък са неопределени.

- При намерен елемент резултатът е индекс `>= 0`.
- При липсващ елемент резултатът е `-(insertionPoint) - 1`.
- Позицията за вмъкване се възстановява с `-result - 1`, само ако `result < 0`.
- При равни елементи няма гаранция кое срещане ще бъде върнато.
- При празен списък резултатът е `-1`, а позицията за вмъкване е `0`.

За `[10, 20, 20, 30, 40]` числото `25` трябва да се вмъкне на индекс `3`,
затова търсенето връща `-4`. Проверка само с `result == -1` е недостатъчна.
Намереният индекс се отнася до текущия сортиран списък.

Двоичното търсене използва `compareTo` или `Comparator`, а търсенето в
`ArrayList` чрез `contains` и `indexOf` — `equals`. При сравнение на низове само
по дължина `"pear"` и `"kiwi"` са еквивалентни за компаратора, но не са равни
низове. Изберете критерий, който съответства на смисъла на търсенето.

При `ArrayList` линейното търсене е `O(n)`, а двоичното търсене в вече сортиран
списък е `O(log n)`. Подготовката чрез сортиране също има цена; тя не е част
от самото търсене. При `LinkedList` придвижването до елементите може да изисква
линейно време, въпреки логаритмичния брой сравнения.

### Помощни алгоритми от Collections

| Метод | Приложение |
| --- | --- |
| `min(collection)`, `max(collection)` | Най-малък или най-голям елемент по естествения ред. |
| `min(collection, comparator)`, `max(collection, comparator)` | Крайна стойност по зададен критерий. |
| `frequency(collection, value)` | Брой срещания според `equals`; `0`, ако няма съвпадение. |
| `reverse(list)` | Обръща текущия ред на място. |
| `shuffle(list)` | Разбърква елементите на място. |
| `swap(list, i, j)` | Разменя елементите на два валидни индекса. |

`min` и `max` хвърлят `NoSuchElementException` за празна колекция. Проверявайте
`isEmpty()`, когато празният вход е допустим. `reverse` не сортира — обръща
съществуващата последователност. `shuffle` запазва елементите и броя повторения;
възможно е да се получи и първоначалният ред.

### Премахване и преобразуване с lambda

`removeIf(predicate)` премахва всички елементи, за които условието е `true`,
и връща дали е премахнат поне един. Условието е `Predicate<T>` — функция
от елемент към `boolean`, например `name -> name.length() < 4`.

`List.replaceAll(operator)` заменя всеки елемент с резултата от операцията.
Операторът е `UnaryOperator<T>` — приема и връща стойност от същия тип.
Например `names.replaceAll(String::trim)` премахва крайните интервали от всеки
низ. Размерът не се променя, а методът връща `void`.

И двата метода променят съществуващата колекция. Празен променяем списък остава
празен. Не премахвайте директно от списъка в обикновен `for-each` цикъл;
използвайте `removeIf` или подходящо извикване на `Iterator.remove()`.

### Подсписък и копие

`list.subList(from, to)` включва индекс `from` и изключва `to`. Границите трябва
да удовлетворяват `0 <= from <= to <= size()`; при `from == to` диапазонът е празен.
Резултатът е **изглед**, свързан с оригиналния списък. `view.set(...)` се отразява
в оригинала, а `view.clear()` премахва диапазона от него.

`new ArrayList<>(view)` създава отделен списък. Вмъкване, замяна и изтриване
в копието не променят структурата на оригинала. Това е плитко копие: ако
елементите са променяеми обекти, двата списъка могат да сочат едни и същи обекти.

Докато използвате изгледа, не правете структурни промени директно в оригинала.
След такава промяна поведението на стария изглед е неопределено и често води
до `ConcurrentModificationException`. Създайте нов изглед при необходимост.

## Примерни проблеми

### Примерен проблем 1 — Участници и повторения

Имате списък с имена, в който един участник се среща повече от веднъж.
Намерете първото и последното срещане, вмъкнете нов участник и поправете име.
С отделен списък от числа сравнете двата варианта на `remove`.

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

Проверка:

```bash
javac ListSearchDemo.java
java ListSearchDemo
```

Очакван резултат:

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

`add` увеличава размера, а `set` връща замененото име. Премахването по стойност
изтрива само първото `10`, затова другото остава.

### Примерен проблем 2 — Търсене на книга по ISBN

В каталог има различни обекти за книга с един ISBN. Търсенето трябва да ги
разпознава като еднакви по ISBN, въпреки различните референции и заглавия.
Класът `Book` е локален за този пример и не зависи от други упражнения.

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

Компилирайте и стартирайте `BookEqualityDemo`. Очакван резултат:

```text
Same reference: false
Equal ISBN: true
Contains: true
First: 0
Last: 2
Frequency: 2
Unique ISBNs: 2
```

Търсещият обект не е добавен в списъка, но `contains` намира равен обект.
Съгласуваният `hashCode` позволява на `HashSet` да премахне повторението.

### Примерен проблем 3 — Търсене и вмъкване в сортиран списък

Подредете числата, намерете `30` и определете къде да добавите липсващото `25`,
без да нарушите реда. След това потърсете дума по дължина чрез `Comparator`.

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

Компилирайте и стартирайте `BinarySearchDemo`. Очакван резултат:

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

`pear` е намерена по дължина, но `kiwi` отсъства като стойност. Този компаратор
е подходящ за търсене по дължина, а не за установяване на точно текстово съвпадение.

### Примерен проблем 4 — Анализ и пренареждане

За измервания `[30, 10, 20, 20]` намерете най-малката и най-голямата стойност,
пребройте срещанията на `20` и пренаредете списъка. Проверете, че разбъркването
запазва стойностите и повторенията, като сравните сортирани копия.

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

Компилирайте и стартирайте `CollectionAlgorithmsDemo`. Очакван резултат:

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

Фиксираният генератор прави демонстрацията възпроизводима. Проверката не зависи
от конкретната пермутация и не изисква новият ред непременно да е различен.

### Примерен проблем 5 — Почистване на имена

Премахнете празните низове и низовете само с празни символи, изчистете крайните
интервали и запазете имената с поне четири символа. Входът не съдържа `null`.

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

Компилирайте и стартирайте `BulkUpdateDemo`. Очакван резултат:

```text
Removed blanks: true
Cleaned: [Ana, Ivan, Ana]
At least 4 characters: [Ivan]
Removed again: false
Empty removal: false
```

`String::isBlank` проверява условие, а `String::trim` връща нов текст за замяна.
Оригиналният списък се обновява и при двете операции.

### Примерен проблем 6 — Изглед към част от списък

Изберете двамата средни участници. Поправете име през изгледа и премахнете
избрания диапазон, като запазите отделно копие на първоначалните две имена.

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

Компилирайте и стартирайте `SubListDemo`. Очакван резултат:

```text
View: [Boris, Vera]
Original after set: [Ana, Bob, Vera, Dana]
Copy: [Boris, Vera]
Original after clear: [Ana, Dana]
Copy after clear: [Boris, Vera]
Empty range: []
```

Промяната през `view` достига оригинала. Списъкът `copy` запазва собствената
си последователност от референции.

## Допълнителен материал — итератор и непроменяеми списъци

`listIterator()` позволява обхождане напред и назад чрез `hasNext`/`next` и
`hasPrevious`/`previous`. `set` заменя последния върнат елемент, а `add` вмъква
на текущата позиция на курсора. Промените по време на обхождането се правят
чрез итератора, за да остане позицията му съгласувана със списъка.

`List.of(...)` създава списък, който не позволява добавяне, премахване или
замяна. `List.copyOf(collection)` създава такъв списък от текущите елементи;
последващи промени в структурата на източника не се отразяват в него.
И двата метода отхвърлят `null`. Те не замразяват състоянието на самите обекти.
Операция за промяна на непроменяем списък хвърля `UnsupportedOperationException`.
Използвайте `new ArrayList<>(...)`, когато са необходими промени.

### Примерен проблем 7 — Копие за отчет и редактиране с итератор

Запазете имената за отчет, след което редактирайте работния списък с итератор
и го обходете в обратен ред. Отчетът трябва да запази първоначалните имена.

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

Компилирайте и стартирайте `ListExtrasDemo`. Очакван резултат:

```text
Original: [Ana, Ivan]
Snapshot: [Ana, Ivan]
Edited: [Maria, Ivo, Georgi]
Backwards: [Georgi, Ivo, Maria]
```

## Справочна документация

- [List — операции по индекс, търсене и подсписъци](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html)
- [Collection — общи операции и removeIf](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Collection.html)
- [Collections — двоично търсене и помощни алгоритми](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Collections.html)
