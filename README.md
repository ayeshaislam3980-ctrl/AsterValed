# AsterVale

AsterVale City Planner is a Java console application for managing a fictional city's two-way road network. It supports location lookup, graph editing, connectivity checks, fibre planning, ambulance dispatch and fire station placement.

## City map

![AsterVale road map](city_graph.png)

The initial city contains 16 locations and 28 roads. Red markers indicate hospitals. Road labels are distances in kilometres.

## Run in Eclipse

1. Install a JDK such as Java 17 and open Eclipse.
2. Choose **File → Import → General → Existing Projects into Workspace** and select the AsterVale folder.
3. Open `src/Main.java` and choose **Run As → Java Application**.
4. Keep the launch working directory set to the project folder so `data/city.txt` can be found.

For a command line run, open a terminal in the project folder and run

```text
javac -d bin src/*.java
java -cp bin Main
```

Changes made in the menu last for the current session. Restarting reloads the original file. Location names are case-sensitive and use letters, digits or underscores. Roads have positive distances and are undirected.

## Modules and output

The images below are rendered captures of console output from the Java program.

### 1. Location Directory

The directory uses a string hash and separate chaining. A collision is counted for each entry beyond the first in a bucket.

![Location directory output](screenshots/01-directory.png)

### 2. City Map

The same roads are stored in an adjacency list and a distance matrix. The map menu also supports adding and removing roads and showing the busiest junction.

![City map output](screenshots/02-map.png)

### 3. Network Check

BFS and DFS visit the reachable locations. Connectivity checks enumerate separate areas, and BFS finds a route with the fewest roads.

![Network check output](screenshots/03-network.png)

### 4. Fibre Network Planner

Kruskal uses a custom union-find structure. Prim uses a custom binary min-heap and starts at the chosen central office. Both produce the same total on a connected city. For a disconnected city, Kruskal produces a spanning forest and Prim covers only the starting area.

![Fibre planner output](screenshots/04-fibre.png)

### 5. Emergency Dispatch

Dijkstra finds the nearest reachable hospital. An optional road closure is applied for the comparison and then reopened.

![Emergency dispatch output](screenshots/05-dispatch.png)

### 6. Fire Station Planner

Floyd–Warshall calculates all-pairs distances and records the next hop for route reconstruction. The recommendation minimizes the maximum distance to any location. A disconnected city has no single station that can reach every location.

![Fire station output](screenshots/06-fire.png)

## Time complexity

Here `V` is the number of locations, `E` is the number of roads, and `L` is the length of a location name.

| Operation | Time |
| --- | --- |
| Hash lookup | Average O(L + L × α), worst O(L × V), where α is the load factor |
| BFS / DFS | O(V + E) |
| Connected areas | O(V + E) for graph visits, with up to O(V²) additional array initialization in this implementation |
| Kruskal | O(E log E) |
| Prim with edge heap | O(E log E) |
| Dijkstra with heap | O((V + E) log(V + E)) |
| Floyd–Warshall | O(V³) |
| Fire station selection after Floyd–Warshall | O(V²) |

The matrix uses O(V²) space. Graph edits rebuild the representations, which costs O(V² + E log E) in the worst case. The file loader performs these rebuilds as it adds entries.

## Input format

`data/city.txt` starts with the location and road counts. Each following location has a name and type, `H` for hospital or `N` for normal. Each road then has two location names and its distance in kilometres.
