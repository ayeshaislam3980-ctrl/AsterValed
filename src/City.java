import java.io.IOException;
import java.nio.file.*;
import java.util.*;

final class City {
    static final double INF = Double.POSITIVE_INFINITY;
    static final class Place {
        final String name;
        final char type;
        int index;
        Place(String name, char type, int index) {
            this.name = name; this.type = type; this.index = index;
        }
    }
    static final class Road {
        final int a, b;
        final double km;
        Road(int a, int b, double km) { this.a=a; this.b=b; this.km=km; }
        int other(int v) { return v == a ? b : a; }
    }
    static final class Directory {
        final List<List<Place>> buckets = new ArrayList<>();
        int size, collisions;
        Directory(int capacity) {
            for (int i=0;i<capacity;i++) buckets.add(new ArrayList<Place>());
        }
        int hash(String s) {
            long h=0;
            for (int i=0;i<s.length();i++) h=(31*h+s.charAt(i))%buckets.size();
            return (int)h;
        }
        Place get(String s) {
            for (Place p:buckets.get(hash(s))) if(p.name.equals(s)) return p;
            return null;
        }
        void put(Place p) {
            if(get(p.name)!=null) throw new IllegalArgumentException("Duplicate location.");
            List<Place> bucket=buckets.get(hash(p.name));
            if(!bucket.isEmpty()) collisions++;
            bucket.add(p); size++;
        }
        void remove(String s) {
            List<Place> bucket=buckets.get(hash(s));
            if(bucket.removeIf(p -> p.name.equals(s))) {
                size--; if(!bucket.isEmpty()) collisions--;
            }
        }
    }
    final List<Place> places=new ArrayList<>();
    final List<Road> roads=new ArrayList<>();
    Directory directory=new Directory(23);
    List<List<Road>> adj=new ArrayList<>();
    double[][] matrix=new double[0][0];
    String name(int i) { return places.get(i).name; }
    int size() { return places.size(); }
    int index(String name) {
        Place p=directory.get(name);
        if(p==null) throw new IllegalArgumentException("Location not found: "+name);
        return p.index;
    }
    void addPlace(String name,char type) {
        if(!name.matches("[A-Za-z0-9_]+") || (type!='H' && type!='N'))
            throw new IllegalArgumentException("Use letters, digits or underscores and type H or N.");
        Place p=new Place(name,type,size());
        directory.put(p); places.add(p); rebuild();
    }
    void removePlace(String name) {
        int v=index(name);
        List<Road> keep=new ArrayList<>();
        for(Road r:roads) if(r.a!=v && r.b!=v)
            keep.add(new Road(r.a>v?r.a-1:r.a,r.b>v?r.b-1:r.b,r.km));
        roads.clear(); roads.addAll(keep);
        places.remove(v); directory.remove(name);
        for(int i=0;i<size();i++) places.get(i).index=i;
        rebuild();
    }
    void addRoad(int a,int b,double km) {
        if(a==b || !Double.isFinite(km) || km<=0) throw new IllegalArgumentException("Road needs distinct endpoints and positive distance.");
        if(Double.isFinite(matrix[a][b])) throw new IllegalArgumentException("Road already exists.");
        roads.add(new Road(a,b,km)); rebuild();
    }
    void removeRoad(int a,int b) {
        if(!roads.removeIf(r -> (r.a==a && r.b==b)||(r.a==b && r.b==a)))
            throw new IllegalArgumentException("Road not found.");
        rebuild();
    }
    void rebuild() {
        int n=size(); adj=new ArrayList<>(); matrix=new double[n][n];
        for(int i=0;i<n;i++) {
            adj.add(new ArrayList<>()); Arrays.fill(matrix[i],INF); matrix[i][i]=0;
        }
        for(Road r:roads) {
            adj.get(r.a).add(r); adj.get(r.b).add(r);
            matrix[r.a][r.b]=matrix[r.b][r.a]=r.km;
        }
        for(int i=0;i<n;i++) {
            final int v=i;
            adj.get(i).sort(Comparator.comparingInt(r -> r.other(v)));
        }
    }
    static City load(Path path) throws IOException {
        List<String> lines=new ArrayList<>();
        for(String line:Files.readAllLines(path)) if(!line.trim().isEmpty()) lines.add(line.trim());
        if(lines.isEmpty()) throw new IOException("Empty city file.");
        String[] header=lines.get(0).split("\\s+");
        int n=Integer.parseInt(header[0]), m=Integer.parseInt(header[1]);
        if(n<0 || m<0 || lines.size()!=1+n+m) throw new IOException("Invalid location or road count.");
        City c=new City();
        for(int i=1;i<=n;i++) {
            String[] s=lines.get(i).split("\\s+");
            c.addPlace(s[0],s[1].charAt(0));
        }
        for(int i=n+1;i<lines.size();i++) {
            String[] s=lines.get(i).split("[,\\s]+");
            c.addRoad(c.index(s[0]),c.index(s[1]),Double.parseDouble(s[2]));
        }
        return c;
    }
}
