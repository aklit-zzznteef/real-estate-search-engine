# Real Estate Search Engine

A Java command-line program that ranks property listings by budget and floor area. Buyers can keep several searches open at once. If a listing changes price, the program rejects purchases from the old search while keeping the other results in place.

## Run the example

From the repository root, use a JDK with `javac` and `java` on your path. Tested with JDK 21. No external libraries are required.

```sh
mkdir build
javac -d build -sourcepath src src/Main.java
java -cp build Main examples/input.txt build/output.txt
```

Compare `build/output.txt` with [the expected output](examples/expected-output.txt). The single `ERROR` is intentional.

## How ranking works

In the [example](examples/input.txt), `Search first 250 80 4` asks for up to four properties with a budget of 250 and a preferred minimum area of 80. The search fills any remaining slots with progressively weaker matches.

| Index | Listing | Price | Area | Priority | Matches |
| ---: | --- | ---: | ---: | --- | --- |
| 0 | A | 240 | 90 | P1 | Both preferences |
| 1 | B | 180 | 65 | P2 | Budget only |
| 2 | C | 260 | 100 | P3 | Area only |
| 3 | D | 275 | 55 | P4 | Neither |

Within a priority group, lower prices come first. Ties favor larger properties, then earlier insertions. A price update gives the listing a new insertion order.

After `Update A 220`, the command `Buy first 0` fails because A has changed since the search. The result at index 1 still points to B, so `Buy first 1` succeeds. A fresh search lets the buyer purchase A at its updated price.

## Commands

Pass an input file and an output file to `Main`. Each nonblank input line contains one case-sensitive command. Use well-formed arguments and integer prices and areas. All state lasts for one run.

| Command | Effect |
| --- | --- |
| `Add id price area` | Register a property. Sold and removed IDs stay reserved. |
| `Count` | Count active listings. |
| `Update id price` | Change the price and invalidate previous results for that listing. |
| `Remove id` | Withdraw an active listing. |
| `TotalPrice budget area` | Sum prices for active listings meeting both preferences. |
| `Search session budget area limit` | Open a ranked search with up to the requested number of results. |
| `Buy session index` | Purchase a still-valid result by zero-based index. The session stays open. |
| `Close session` | Discard the session and release its ID. |

## Implementation

- [HouseAVLTree](src/HouseAVLTree.java) indexes active properties. Each node tracks price and area bounds and a subtree price sum. A total-price query can skip an entire branch or take its cached sum when every listing qualifies.
- [StringHashTable](src/StringHashTable.java) stores property and session IDs in separate tables. Each bucket uses an AVL tree to handle collisions.
- [RealEstateSystem](src/RealEstateSystem.java) coordinates commands. Each [search entry](src/SearchEntry.java) stores a reference to a property and the version seen at search time. A purchase checks both the version and the active flag.

### Performance

For **n** active listings, insertion and removal in the property index take **O(log n)**. A price change removes and reinserts one listing. Search and total-price queries can visit **O(n)** nodes in the worst case. A session with **k** results stores **O(k)** entries. Hash table operations take **O(log(b + 1))** comparisons for a nonempty bucket with **b** entries, excluding resizing and the cost of hashing the key.

Developed as a data structures coursework project. The command-line entry point adapts the supplied starter code. The example data is synthetic.
