# java-lru-sketch

A tiny Java command-line demo for an access-ordered LRU cache. It uses only the
standard library and prints each operation with the cache ordered from least
recently used to most recently used.

## Run

```sh
javac src/Main.java
java -cp src Main
```

Pass a capacity followed by operations to run a custom trace:

```sh
java -cp src Main 2 put:a=1 put:b=2 get:a put:c=3
```

Operations use one of these forms:

- `put:key=value` stores or updates a value and promotes the key to MRU.
- `get:key` reads a value, promotes hits to MRU, and leaves misses unchanged.

## Example

```text
LRU cache capacity: 2
Operations: put:a=1 put:b=2 get:a put:c=3

 1. put:a=1            stored new entry as MRU
    LRU -> MRU: [a=1]
 2. put:b=2            stored new entry as MRU
    LRU -> MRU: [a=1, b=2]
 3. get:a              hit a=1, promoted to MRU
    LRU -> MRU: [b=2, a=1]
 4. put:c=3            stored new entry as MRU
    evicted: b=2
    LRU -> MRU: [a=1, c=3]
```
