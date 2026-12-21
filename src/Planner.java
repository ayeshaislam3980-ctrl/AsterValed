import java.nio.file.*;
import java.util.*;

final class Planner {
    City c;
    Algorithms a;
    final Scanner in=new Scanner(System.in);
    static String km(double d) {
        return Double.isFinite(d)?String.format(Locale.US,"%.1f",d):"INF";
    }
    String read(String prompt) {
        System.out.print(prompt); return in.nextLine().trim();
    }
    int place(String prompt) { return c.index(read(prompt)); }
    int choice(String prompt) { return Integer.parseInt(read(prompt)); }
    void run() {
        try {
            c=City.load(Paths.get("data","city.txt")); a=new Algorithms(c);
        } catch(Exception e) {
            System.out.println("Cannot load data/city.txt. Run from the project folder. "+e.getMessage()); return;
        }
        while(true) {
            System.out.println("\n=== AsterVale City Planner ===");
            System.out.println("1 Location Directory\n2 City Map\n3 Network Check\n4 Fibre Network Planner\n5 Emergency Dispatch\n6 Fire Station Planner\n0 Exit");
            try {
                switch(choice("Select: ")) {
                    case 1: directory(); break;
                    case 2: map(); break;
                    case 3: traversal(); break;
                    case 4: fibre(); break;
                    case 5: dispatch(); break;
                    case 6: fire(); break;
                    case 0: System.out.println("Goodbye."); return;
                    default: System.out.println("Choose 0 to 6.");
                }
            } catch(IllegalArgumentException e) { System.out.println("Error: "+e.getMessage()); }
            catch(NoSuchElementException e) { return; }
        }
    }
    void directory() {
        System.out.println("1 Search  2 Add  3 Delete  4 Hash table");
        switch(choice("Select: ")) {
            case 1: {
                int i=place("Location: ");
                City.Place p=c.places.get(i);
                System.out.println(p.name+" | "+(p.type=='H'?"Hospital":"Normal"));
                for(City.Road r:c.adj.get(i)) System.out.println("  "+a.road(r));
                if(c.adj.get(i).isEmpty()) System.out.println("  No roads.");
                break;
            }
            case 2: {
                String name=read("Name: "), type=read("Type (H/N): ");
                if(type.length()!=1) throw new IllegalArgumentException("Enter H or N.");
                c.addPlace(name,Character.toUpperCase(type.charAt(0))); System.out.println("Location added."); break;
            }
            case 3: c.removePlace(read("Location: ")); System.out.println("Location deleted with its roads."); break;
            case 4:
                for(int i=0;i<c.directory.buckets.size();i++) {
                    List<String> names=new ArrayList<>();
                    for(City.Place p:c.directory.buckets.get(i)) names.add(p.name);
                    System.out.println(i+" -> "+String.join(", ",names));
                }
                System.out.println("Collisions: "+c.directory.collisions);
                System.out.printf(Locale.US,"Load factor: %.3f%n",(double)c.size()/c.directory.buckets.size()); break;
            default: System.out.println("Invalid selection.");
        }
    }
    void map() {
        System.out.println("1 List  2 Matrix  3 Add road  4 Remove road  5 Statistics");
        switch(choice("Select: ")) {
            case 1:
                for(int i=0;i<c.size();i++) {
                    System.out.print(c.name(i)+": ");
                    for(City.Road r:c.adj.get(i)) System.out.print(c.name(r.other(i))+"("+km(r.km)+") ");
                    System.out.println();
                } break;
            case 2:
                System.out.print("Index "); for(int i=0;i<c.size();i++) System.out.printf("%7d",i);
                System.out.println();
                for(int i=0;i<c.size();i++) {
                    System.out.printf("%3d   ",i);
                    for(int j=0;j<c.size();j++) System.out.printf("%7s",km(c.matrix[i][j]));
                    System.out.println("  "+c.name(i));
                } break;
            case 3: {
                int u=place("From: "), v=place("To: ");
                c.addRoad(u,v,Double.parseDouble(read("Distance km: "))); System.out.println("Road added."); break;
            }
            case 4: {
                int u=place("From: "), v=place("To: "); c.removeRoad(u,v); System.out.println("Road removed."); break;
            }
            case 5: {
                System.out.println("Locations: "+c.size()+" | Roads: "+c.roads.size());
                int max=0; for(List<City.Road> list:c.adj) max=Math.max(max,list.size());
                List<String> names=new ArrayList<>();
                for(int i=0;i<c.size();i++) if(c.adj.get(i).size()==max) names.add(c.name(i));
                System.out.println("Busiest junction: "+String.join(", ",names)+" ("+max+" roads)"); break;
            }
            default: System.out.println("Invalid selection.");
        }
    }
    String names(List<Integer> order) {
        List<String> names=new ArrayList<>(); for(int i:order) names.add(c.name(i));
        return String.join(" -> ",names);
    }
    void traversal() {
        System.out.println("1 BFS and DFS  2 Connectivity  3 Fewest roads");
        switch(choice("Select: ")) {
            case 1: {
                int u=place("Start: ");
                System.out.println("BFS: "+names(a.bfs(u,null)));
                System.out.println("DFS: "+names(a.dfs(u))); break;
            }
            case 2: {
                List<List<Integer>> groups=a.components();
                System.out.println(groups.size()<=1?"City is connected.":"City is disconnected.");
                for(int i=0;i<groups.size();i++) System.out.println("Area "+(i+1)+": "+names(groups.get(i))); break;
            }
            case 3: {
                int u=place("From: "), v=place("To: ");
                int[] prev=new int[c.size()]; Arrays.fill(prev,-1); a.bfs(u,prev);
                String route=a.route(u,v,prev);
                if(route.equals("No route")) System.out.println(route);
                else {
                    int count=0; for(int x=v;x!=u;x=prev[x]) count++;
                    System.out.println(route+" | "+count+" roads");
                } break;
            }
            default: System.out.println("Invalid selection.");
        }
    }
    void fibre() {
        if(c.size()==0) { System.out.println("No locations."); return; }
        int start=place("Central office: ");
        System.out.println("Kruskal"); List<City.Road> k=a.kruskal();
        System.out.println("Prim"); List<City.Road> p=a.prim(start);
        double kt=0, pt=0;
        for(City.Road r:k) kt+=r.km;
        for(City.Road r:p) { pt+=r.km; System.out.println("SELECT "+a.road(r)); }
        System.out.println("Kruskal total: "+km(kt)+" km");
        System.out.println("Prim total: "+km(pt)+" km");
        if(k.size()!=c.size()-1) System.out.println("City disconnected. Kruskal covers all areas; Prim covers the central office area only.");
        else System.out.println("Totals match: "+(Math.abs(kt-pt)<1e-8));
    }
    static final class Dispatch {
        int hospital=-1;
        double distance=City.INF;
        String route="No reachable hospital";
    }
    Dispatch nearest(int emergency) {
        Algorithms.Paths paths=a.dijkstra(emergency);
        Dispatch d=new Dispatch();
        for(int i=0;i<c.size();i++) if(c.places.get(i).type=='H' && paths.dist[i]<d.distance) {
            d.hospital=i; d.distance=paths.dist[i];
            LinkedList<String> route=new LinkedList<>();
            for(int v=i;v!=-1;v=paths.prev[v]) {
                route.addLast(c.name(v)); if(v==emergency) break;
            }
            d.route=String.join(" -> ",route);
        }
        return d;
    }
    void showDispatch(Dispatch d) {
        if(d.hospital<0) System.out.println("No hospital can reach the emergency.");
        else System.out.println(d.route+" : "+km(d.distance)+" km");
    }
    void dispatch() {
        int emergency=place("Emergency location: ");
        Dispatch before=nearest(emergency); showDispatch(before);
        if(!read("Close a road? (y/n): ").equalsIgnoreCase("y")) return;
        int u=place("Road from: "), v=place("Road to: ");
        if(!Double.isFinite(c.matrix[u][v]) || u==v) throw new IllegalArgumentException("Road not found.");
        double length=c.matrix[u][v]; c.removeRoad(u,v);
        try {
            Dispatch after=nearest(emergency); System.out.println("After closure:"); showDispatch(after);
            if(Double.isFinite(before.distance) && Double.isFinite(after.distance))
                System.out.println("Additional distance: "+km(after.distance-before.distance)+" km");
        } finally { c.addRoad(u,v,length); }
        System.out.println("Road reopened after comparison.");
    }
    void fire() {
        Algorithms.AllPairs f=a.floyd(); int n=c.size();
        System.out.println("Shortest distances (km), indexed by location");
        System.out.print("Index "); for(int i=0;i<n;i++) System.out.printf("%7d",i);
        System.out.println();
        for(int i=0;i<n;i++) {
            System.out.printf("%3d   ",i);
            for(int j=0;j<n;j++) System.out.printf("%7s",km(f.dist[i][j]));
            System.out.println("  "+c.name(i));
        }
        double best=City.INF; List<String> winners=new ArrayList<>();
        for(int i=0;i<n;i++) {
            double far=0; for(int j=0;j<n;j++) far=Math.max(far,f.dist[i][j]);
            if(far<best-1e-9) { best=far; winners.clear(); winners.add(c.name(i)); }
            else if(Double.isFinite(far) && Math.abs(far-best)<1e-9) winners.add(c.name(i));
        }
        if(winners.isEmpty()) System.out.println("No single station can reach every location.");
        else System.out.println("Recommended: "+String.join(", ",winners)+" | farthest distance "+km(best)+" km");
        if(n==0) return;
        int u=place("Path from: "), v=place("Path to: ");
        if(f.next[u][v]<0) { System.out.println("No route."); return; }
        List<String> route=new ArrayList<>(); route.add(c.name(u));
        for(int x=u;x!=v;) { x=f.next[x][v]; route.add(c.name(x)); }
        System.out.println(String.join(" -> ",route)+" : "+km(f.dist[u][v])+" km");
    }
}
