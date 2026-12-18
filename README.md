# Last Station

A Java Data Structures mini-project (**Last Station** / ایستگاه آخر) implementing custom linked data structures, a manual rail-yard simulation engine (`StationEngine`), an ANSI ASCII terminal UI (`TuiView`), and Huffman event-log compression (`HuffmanCodec`) without using built-in collection or container classes.

## Project Structure

```text
├───app
│       Main.java
│       TuiView.java
│
├───ds
│       LinkedList.java
│       Queue.java
│       Stack.java
│       WagonNode.java
│
├───huffman
│       HuffmanCodec.java
│       HuffmanDemo.java
│       HuffmanNode.java
│
└───station
        EventLog.java
        IdRegistry.java
        Result.java
        StationEngine.java
```

## Current Status

### Implemented

* **Application & TUI (`app`)**:
  * `Main`: Interactive entry point validating positive `m` and `W` limits, parsing case-insensitive commands, enforcing exact argument counts, routing invalid commands/arguments to `recordFailure` (`F`), and releasing wagons via `shutdown()` on exit.
  * `TuiView`: ASCII-framed terminal dashboard with ANSI colors, capacity/weight progress bars (`m` and `W`), section tables (`SHOW`), command help (`HELP`), and compression report screens (`COMPRESS`).
* **Custom Data Structures (`ds`)**:
  * `WagonNode`: Node representing a train wagon with `id`, `weight`, and a `next` pointer.
  * `LinkedList`: Singly linked list maintaining `head`, `tail`, and `size` with $O(1)$ `addFirst`, `removeFirst`, and `addLast`, plus `peekFirst`, `clear`, and `isEmpty`.
  * `Queue`: FIFO wrapper over `LinkedList` providing $O(1)$ `enqueue`, `dequeue`, `peek`, `isEmpty`, and `size`, plus $O(n)$ `clear`.
  * `Stack`: LIFO wrapper over `LinkedList` enforcing `maxCount` ($m$) and `maxWeight` ($W$), tracking `currentWeight`, and supporting $O(1)$ `push`, `pop`, `peek`, `isFull`, `isEmpty`, and `wouldExceedWeight`.
* **Station Engine (`station`)**:
  * `Result`: Immutable outcome wrapper holding `success` and `message`.
  * `IdRegistry`: Dynamic-array ID tracker (initial capacity `16`, doubling on resize) ensuring wagon IDs are never reused even after `DEQ`.
  * `EventLog`: Appends valid event symbols in `['A', 'F']` (`A`–`E` for successful operations, `F` for rejections).
  * `StationEngine`: Implements `enqueue` (`ENQ`, allowing weights $> W$ until `PUSH`), `push` (`PUSH`), `pop` (`POP`), `bypass` (`BYPASS`), `dequeue` (`DEQ`), `find` (`FIND`, 1-based indexing from front/top), `compress` (`COMPRESS`), `recordFailure`, `shutdown`, and read-only state accessors.
* **Huffman Compression (`huffman`)**:
  * `HuffmanNode`: Binary tree node storing `symbol` (`'\0'` for internal nodes), `freq`, creation `order`, `left`, and `right`.
  * `HuffmanCodec`: Case-normalized (`A`–`F`) frequency counting, tie-broken tree construction (ordered by frequency then creation `order`, linear-scan `extractMin` giving $O(k^2)$ where $k \le 6$), code generation (`0` = left, `1` = right; single-symbol `"0"`), `encode`, `decode` (rejecting invalid bits and incomplete/null-path states), round-trip check (`Decode(Encode(S)) == S`), $3L$ baseline ratio/reduction metrics, merge log, ASCII tree text, and full `compress` report.
  * `HuffmanDemo`: Standalone CLI runner accepting an event string via `args[0]` or standard input (`stdin`).

### Remaining / Presentation Checks

* Run live terminal verification for all required edge cases during presentation:
  * Normal operation flows and exact boundary hits on `m` and `W`.
  * Separate rejections for wagon-count capacity (`m`) and weight limit (`W`).
  * Duplicate IDs (including IDs previously dispatched with `DEQ`).
  * Missing/extra arguments, invalid numeric values, unknown commands, and operations on empty structures.
  * Huffman edge cases: empty log ($L = 0$), single-symbol log ($k = 1$), and standalone `AABBCDEF`.

## Command Reference

| Keyword | Syntax | Event Symbol | Description |
| --- | --- | --- | --- |
| `ENQ` | `ENQ <id> <weight>` | `A` | Add a new wagon to the input queue |
| `PUSH` | `PUSH` | `B` | Move front of input queue to top of stack |
| `POP` | `POP` | `C` | Move top of stack to end of output queue |
| `BYPASS` | `BYPASS` | `D` | Move front of input queue directly to output queue |
| `DEQ` | `DEQ` | `E` | Remove front wagon from output queue (final dispatch) |
| `FIND` | `FIND <id>` | — | Search all sections (1-based index) without modifying state |
| `SHOW` | `SHOW` | — | Display full station state table and capacities |
| `COMPRESS` | `COMPRESS` | — | Run Huffman compression report on recorded events |
| `HELP` | `HELP` | — | Display available commands and rules |
| `EXIT` | `EXIT` | — | Release remaining wagons and exit |

## Event Symbols (`EventLog` & Huffman)

| Symbol | Meaning |
| --- | --- |
| `A` | Successful `ENQ` (input queue) |
| `B` | Successful `PUSH` (input queue → stack) |
| `C` | Successful `POP` (stack → output queue) |
| `D` | Successful `BYPASS` (input queue → output queue) |
| `E` | Successful `DEQ` (output queue exit) |
| `F` | Rejected / failed operation |

### Compression Metrics

For a non-empty event log of length $L$ encoded in $B$ bits using Huffman coding (compared against a 3-bit fixed-width baseline for 6 symbols):

$$
\text{Ratio} = \frac{B}{3 \times L}
$$

$$
\text{Reduction} = 100 \times \left(1 - \frac{B}{3 \times L}\right)
$$

## Build & Run

Compile all sources from the project root (containing `app/`, `ds/`, `huffman/`, and `station/`):

```bash
javac -encoding UTF-8 -d out app/*.java ds/*.java huffman/*.java station/*.java
```

Run the interactive station TUI:

```bash
java -cp out app.Main
```

Run the standalone Huffman demo:

```bash
# Via command-line argument
java -cp out huffman.HuffmanDemo AABBCDEF

# Or interactively via stdin
java -cp out huffman.HuffmanDemo
```

## Notes & Caveats

* `HuffmanCodec.compress` normalizes input to uppercase before calculating frequencies and rebuilding the tree/codes; `HuffmanCodec.encode` uses the codes built for the current tree.
* `StationEngine.shutdown()` clears both queues and pops all remaining wagons from the stack without printing or recording log events.
* Node ownership is preserved across transfers: `PUSH`, `POP`, and `BYPASS` detach and reattach the existing `WagonNode` without creating copies.