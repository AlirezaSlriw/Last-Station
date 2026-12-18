# Last Station

A Java Data Structures mini-project (**Last Station**) implementing custom linked data structures, a manual rail-yard simulation engine (`StationEngine`), and Huffman event-log compression (`HuffmanCodec`) without using built-in collection or container classes.

## Project Structure

```
├───app
│       Main.java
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

* **Custom Data Structures (`ds`)**:

  * `WagonNode`: Node representing a train wagon with `id`, `weight`, and a `next` pointer.

  * `LinkedList`: Singly linked list maintaining `head`, `tail`, and `size` with $O(1)$ `addFirst`, `removeFirst`, and `addLast`, plus `peekFirst`, `clear`, and `isEmpty`.

  * `Queue`: FIFO wrapper over `LinkedList` providing $O(1)$ `enqueue`, `dequeue`, `peek`, `isEmpty`, and `size`, plus $O(n)$ `clear`.

  * `Stack`: LIFO wrapper over `LinkedList` enforcing `maxCount` ($m$) and `maxWeight` ($W$), tracking `currentWeight`, and supporting $O(1)$ `push`, `pop`, `peek`, `isFull`, `isEmpty`, and `wouldExceedWeight`.

* **Station Engine (`station`)**:

  * `Result`: Immutable outcome wrapper holding `success` and `message`.

  * `IdRegistry`: Dynamic-array ID tracker (initial capacity `16`, doubling on resize) ensuring wagon IDs are never reused even after `DEQ`.

  * `EventLog`: Appends valid event symbols in `['A', 'F']` (`A`–`E` for successful operations, `F` for rejections).

  * `StationEngine`: Implements:

    * `enqueue(id, weight)` (`ENQ`): Adds a wagon to the input queue (allows weights $> W$; weight limits are enforced only on `PUSH`).

    * `push()` (`PUSH`): Moves the front wagon from the input queue to the stack if $m$ and $W$ limits are satisfied.

    * `pop()` (`POP`): Moves the top wagon from the stack to the output queue and updates stack weight.

    * `bypass()` (`BYPASS`): Moves the front wagon directly from the input queue to the output queue, bypassing the stack.

    * `dequeue()` (`DEQ`): Removes the front wagon from the output queue (its ID remains registered).

    * `find(id)` (`FIND`): Read-only search across input queue, stack (position 1 = top), and output queue.

    * `compress()` (`COMPRESS`): Runs Huffman compression on the recorded `EventLog`.

    * `recordFailure(message)`, `shutdown()`, and read-only state accessors.

* **Huffman Compression (`huffman`)**:

  * `HuffmanNode`: Binary tree node storing `symbol` (`'\0'` for internal nodes), `freq`, creation `order`, `left`, and `right`.

  * `HuffmanCodec`: Frequency counting for `A`–`F`, tie-broken tree construction (ordered by frequency then creation `order`, linear-scan `extractMin` giving $O(k^2)$ where $k \le 6$), code generation (`0` = left, `1` = right; single-symbol edge case `"0"`), `encode`, `decode`, round-trip verification (`Decode(Encode(S)) == S`), $3L$ fixed-width baseline ratio and reduction metrics, merge log, ASCII tree text, and full `compress` report.

  * `HuffmanDemo`: Standalone CLI runner accepting an event string via `args[0]` or standard input (`stdin`).

### TODO / Remaining Work

* `app.Main`: Currently empty; implement startup validation for `m` and `W`, case-insensitive command parsing, exact argument/error validation (`F` logging), ASCII TUI rendering (`SHOW`), `HELP`, and `EXIT` cleanup.

* Wire invalid-command / malformed-argument handling from the TUI layer to `recordFailure` so every rejected command records `F`.

* Add test cases and a short evaluation report covering:

  * Normal operation flows.

  * Reaching exact $m$ and $W$ limits, and separate violations of each limit.

  * Duplicate IDs (including IDs previously removed via `DEQ`).

  * Missing/extra arguments, unknown commands, and operations on empty structures.

  * Huffman edge cases: empty log ($L = 0$) and single-symbol log ($k = 1$).

## Command Reference

| Keyword | Syntax | Event Symbol | Description | 
| ----- | ----- | ----- | ----- | 
| `ENQ` | `ENQ <id> <weight>` | `A` | Add a new wagon to the input queue | 
| `PUSH` | `PUSH` | `B` | Move front of input queue to top of stack | 
| `POP` | `POP` | `C` | Move top of stack to end of output queue | 
| `BYPASS` | `BYPASS` | `D` | Move front of input queue directly to output queue | 
| `DEQ` | `DEQ` | `E` | Remove front wagon from output queue (final dispatch) | 
| `FIND` | `FIND <id>` | — | Search all sections (1-based index) without modifying state | 
| `SHOW` | `SHOW` | — | Display current station state (*TUI — TODO*) | 
| `COMPRESS` | `COMPRESS` | — | Run Huffman compression report on recorded events | 
| `HELP` | `HELP` | — | Display available commands (*TUI — TODO*) | 
| `EXIT` | `EXIT` | — | Release remaining wagons and exit (*TUI — TODO*) | 

## Event Symbols (`EventLog` & Huffman)

| Symbol | Meaning | 
| ----- | ----- | 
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

```
javac -d out app/*.java ds/*.java huffman/*.java station/*.java

```

Run the standalone Huffman demo:

```
# Via command-line argument
java -cp out huffman.HuffmanDemo AABBCDEF

# Or interactively via stdin
java -cp out huffman.HuffmanDemo

```

`app.Main` compiles cleanly, though running `java -cp out app.Main` currently does nothing until the TUI loop is implemented.

## Notes & Caveats

* `HuffmanCodec.encode` uses the codes built for the current tree; `HuffmanCodec.compress` recalculates frequencies and rebuilds the tree and codes for the provided string.

* `StationEngine.shutdown()` clears both queues and pops all remaining wagons from the stack without printing or recording log events.

* Node ownership is preserved across transfers: `PUSH`, `POP`, and `BYPASS` detach and reattach the existing `WagonNode` without creating copies.