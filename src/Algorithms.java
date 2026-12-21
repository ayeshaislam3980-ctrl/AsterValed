import java.util.*;

final class Algorithms {
    final City c;
    Algorithms(City c) { this.c=c; }
    static final class Sets {
        final int[] parent, rank;
        Sets(int n) {
            parent=new int[n]; rank=new int[n];
            for(int i=0;i<n;i++) parent[i]=i;
        }
        int find(int x) {
            if(parent[x]!=x) parent[x]=find(parent[x]);
            return parent[x];
        }
        boolean union(int a,int b) {
            a=find(a); b=find(b);
            if(a==b) return false;
            if(rank[a]<rank[b]) parent[a]=b;
            else { parent[b]=a; if(rank[a]==rank[b]) rank[a]++; }
            return true;
        }
    }
    static final class MinHeap<T> {
        final ArrayList<T> data=new ArrayList<>();
        final Comparator<T> cmp;
        MinHeap(Comparator<T> cmp) { this.cmp=cmp; }
        boolean empty() { return data.isEmpty(); }
        void add(T x) {
            data.add(x); int i=data.size()-1;
            while(i>0) {
                int p=(i-1)/2;
                if(cmp.compare(data.get(p),x)<=0) break;
                data.set(i,data.get(p)); i=p;
            }
            data.set(i,x);
        }
        T pop() {
            T first=data.get(0), last=data.remove(data.size()-1);
            if(!data.isEmpty()) {
                int i=0;
                while(2*i+1<data.size()) {
                    int j=2*i+1;
                    if(j+1<data.size() && cmp.compare(data.get(j+1),data.get(j))<0) j++;
                    if(cmp.compare(last,data.get(j))<=0) break;
                    data.set(i,data.get(j)); i=j;
                }
                data.set(i,last);
            }
            return first;
        }
    }
    static final class Entry {
        final int v;
        final double d;
        Entry(int v,double d) { this.v=v; this.d=d; }
    }
    List<Integer> bfs(int start,int[] prev) {
        boolean[] seen=new boolean[c.size()];
        ArrayDeque<Integer> q=new ArrayDeque<>();
        List<Integer> order=new ArrayList<>();
        seen[start]=true; q.add(start);
        while(!q.isEmpty()) {
            int u=q.remove(); order.add(u);
            for(City.Road r:c.adj.get(u)) {
                int v=r.other(u);
                if(!seen[v]) {
                    seen[v]=true; if(prev!=null) prev[v]=u; q.add(v);
                }
            }
        }
        return order;
    }
    List<Integer> dfs(int start) {
        boolean[] seen=new boolean[c.size()];
        ArrayDeque<Integer> stack=new ArrayDeque<>();
        List<Integer> order=new ArrayList<>(); stack.push(start);
        while(!stack.isEmpty()) {
            int u=stack.pop(); if(seen[u]) continue;
            seen[u]=true; order.add(u);
            List<City.Road> list=c.adj.get(u);
            for(int i=list.size()-1;i>=0;i--) {
                int v=list.get(i).other(u); if(!seen[v]) stack.push(v);
            }
        }
        return order;
    }
    List<List<Integer>> components() {
        boolean[] seen=new boolean[c.size()];
        List<List<Integer>> groups=new ArrayList<>();
        for(int i=0;i<c.size();i++) if(!seen[i]) {
            List<Integer> group=bfs(i,null);
            for(int v:group) seen[v]=true;
            groups.add(group);
        }
        return groups;
    }
    List<City.Road> kruskal() {
        List<City.Road> sorted=new ArrayList<>(c.roads), chosen=new ArrayList<>();
        sorted.sort(Comparator.comparingDouble(r -> r.km));
        Sets sets=new Sets(c.size());
        for(City.Road r:sorted) {
            boolean ok=sets.union(r.a,r.b);
            System.out.println((ok?"ACCEPT ":"REJECT ")+road(r)+(ok?" (joins components)":" (would form a cycle)"));
            if(ok) chosen.add(r);
        }
        return chosen;
    }
    List<City.Road> prim(int start) {
        boolean[] seen=new boolean[c.size()];
        MinHeap<City.Road> heap=new MinHeap<>(Comparator.comparingDouble(r -> r.km));
        List<City.Road> chosen=new ArrayList<>();
        seen[start]=true;
        for(City.Road r:c.adj.get(start)) heap.add(r);
        while(!heap.empty()) {
            City.Road r=heap.pop();
            if(seen[r.a] && seen[r.b]) continue;
            int v=seen[r.a]?r.b:r.a;
            seen[v]=true; chosen.add(r);
            for(City.Road next:c.adj.get(v)) if(!seen[next.other(v)]) heap.add(next);
        }
        return chosen;
    }
    static final class Paths {
        final double[] dist;
        final int[] prev;
        Paths(int n) {
            dist=new double[n]; prev=new int[n];
            Arrays.fill(dist,City.INF); Arrays.fill(prev,-1);
        }
    }
    Paths dijkstra(int start) {
        Paths p=new Paths(c.size()); p.dist[start]=0;
        MinHeap<Entry> heap=new MinHeap<>(Comparator.comparingDouble(e -> e.d));
        heap.add(new Entry(start,0));
        while(!heap.empty()) {
            Entry e=heap.pop();
            if(e.d>p.dist[e.v]) continue;
            for(City.Road r:c.adj.get(e.v)) {
                int v=r.other(e.v); double d=e.d+r.km;
                if(d<p.dist[v]) {
                    p.dist[v]=d; p.prev[v]=e.v; heap.add(new Entry(v,d));
                }
            }
        }
        return p;
    }
    static final class AllPairs {
        final double[][] dist;
        final int[][] next;
        AllPairs(int n) { dist=new double[n][n]; next=new int[n][n]; }
    }
    AllPairs floyd() {
        int n=c.size(); AllPairs p=new AllPairs(n);
        for(int i=0;i<n;i++) for(int j=0;j<n;j++) {
            p.dist[i][j]=c.matrix[i][j];
            p.next[i][j]=Double.isFinite(c.matrix[i][j])?j:-1;
        }
        for(int k=0;k<n;k++) for(int i=0;i<n;i++) for(int j=0;j<n;j++) {
            double d=p.dist[i][k]+p.dist[k][j];
            if(d<p.dist[i][j]) {
                p.dist[i][j]=d; p.next[i][j]=p.next[i][k];
            }
        }
        return p;
    }
    String road(City.Road r) {
        return c.name(r.a)+" - "+c.name(r.b)+" ("+Planner.km(r.km)+" km)";
    }
    String route(int start,int end,int[] prev) {
        LinkedList<String> names=new LinkedList<>();
        int v=end;
        while(v!=-1) {
            names.addFirst(c.name(v));
            if(v==start) return String.join(" -> ",names);
            v=prev[v];
        }
        return "No route";
    }
}
