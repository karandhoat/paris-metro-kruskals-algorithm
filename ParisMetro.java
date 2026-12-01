import java.io.*;
import java.util.*;
import java.util.Scanner;

class Node<E>{
            E element; //element
            Node<E> prev; //preceeding Node
            Node<E> next; //succeeding Node
            Cluster<E> cluster;


            Node(Node<E> prev, E element, Node<E> next, Cluster cluster){
                this.prev=prev;
                this.element=element;
                this.next=next;
                this.cluster=cluster;
            }

            //getters
            public E getElement(){return this.element;}
            public Cluster<E> getCluster(){return this.cluster;}
            public Node<E> getNext(){return next;}
            public Node<E> getPrev(){return prev;}


            //setters
            public void setElement(E elem){this.element=elem;}
            public void setCluster(Cluster<E> n){this.cluster=n;}
            public void setNext(Node<E> n){next=n;}
            public void setPrev(Node<E> n){prev=n;}
           


        @Override
        public String toString() {
            return "Node("+ this.element+ ")";
        }
            
            
            

    }

class Cluster<E>{
    
    private Cluster<E> prevCluster; //pointer to previous cluster
    private Cluster<E> nextCluster; //pointer to the head of this cluster

    private Node<E> head;                      
    private Node<E> tail;                     
    /** Number of elements in the list */
    private int size = 0;    

    /** Constructs a new empty list. */
    public Cluster(Cluster<E> prevCluster, Cluster<E> nextCluster) {
        head = null;      // head
        tail = head;   // tail 
        this.prevCluster=prevCluster;
        this.nextCluster=nextCluster;
    }

    public void setNextCluster(Cluster<E> c){
        this.nextCluster=c;
    }

    public void setPrevCluster(Cluster<E> c){
        this.prevCluster= c;
    }

    public Cluster<E> getNextCluster(){
        return this.nextCluster;
    }

    public Cluster<E> getPrevCluster(){
        return this.prevCluster;
    }
        
        /**
     * Returns the number of elements in the list.
     * @return number of elements in the list
     */
    public int size(){
        return size;
    };

    /**
     * Tests whether the list is empty.
     * @return true if the list is empty, false otherwise
     */
    public boolean isEmpty(){
        return size==0;
    };

    /**
     * Returns the first Node in the list.
     *
     * @return the first Node in the list (or null, if empty)
     */
    public Node<E> first(){
        if (this.isEmpty()){
        return null;
        }
        return head;
    };

    /**
     * Returns the last Node in the list.
     *
     * @return the last Node in the list (or null, if empty)
     */
    public Node<E> last(){
        if (this.isEmpty()){
        return null;
        }
        return tail;
    }

    /**
     * Returns the Node immediately after Position p.
     * @param p   a Node of the list
     * @return the subsequent Node 
     */
  
    public Node<E> after(Node<E> p) {
        return p.getNext();
    }

    
    /**
     * Appends a cluster c to the end of this Cluster
     * @param c Cluster to be appended
     */
   public void add(Cluster<E> c){
        Node<E> n = c.first();
        n.setPrev(tail);
        tail.setNext(n);
        this.tail=c.tail;
        size=size+c.size;
        
   }

    /**
     * Inserts an element at the back of the list.
     *
     * @param e the new element
     * @return the Node representing the location of the new element
     */
 
    public Node<E> addLast(E e) {
        Node<E> n = new Node(null, e, null, this); //(prev, element, next, )
        if (this.isEmpty()) {
            head=n;
            tail=head;
            size++;
            return n;
        }
        
        n.setPrev(tail);
        tail.setNext(n);
        tail=n;
        size++;
        return n;    
    }

    // Debugging code
    /**
     * Produces a string representation of the contents of the list.
     * This exists for debugging purposes only.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("(");
        Node<E> walk = head;
        while (walk != null) {
            sb.append(walk.getElement());
            walk = walk.getNext();
            if (walk != null)
                sb.append(", ");
        }
        sb.append(")");
        return sb.toString();
    }       
        
}

class Partition<E>{
/**
 * Implements Partition as a linked list
 */

   
    Cluster<E> pheader;
    Cluster<E> ptrailer;
    int size=0;

    public Partition() {
        pheader=new Cluster<>(null, null);
        ptrailer=new Cluster<>(pheader, null);
        pheader.setNextCluster(ptrailer);

    }

    public Node<E> makeCluster(E x){
        Cluster<E> c=new Cluster<>(ptrailer.getPrevCluster(), ptrailer);
        Node<E> pos= c.addLast(x);
        this.addLast(c);
        return pos;

    }
    
    public Node<E> find(Node<E> n){
    
        return n.getCluster().first();

    }
     
    public void union(Node<E> p, Node<E> q){
       
        Cluster<E> a = find(p).getCluster();
        Cluster<E> b = find(q).getCluster();
        if (a==b){ return;}
        Cluster<E> c1 = min(a, b); //cluster to get merged
        Cluster<E> c2 = c1.equals(a)? b: a; //cluster to merge into
        
        c2.add(c1);

        Node<E> curr=c2.first();
        while(curr!=null) {          
            curr.setCluster(c2);
            curr=c2.after(curr);
        }
        
        remove(c1);

    }

    public E element(Node<E> n){
        return n.getElement();

    } 

    public int clusterSize(Node<E> n){
        Node<E> leader=find(n);
        return leader.getCluster().size();
        
    }

    public Node<E>[] clusterPositions(Node<E> p){
        Node<E> n= find(p);
        Cluster<E> c = n.getCluster();
        Node<E>[] positions=new Node[c.size()];
        Node<E> curr=c.first();
        for (int i=0; i<c.size(); i++){
            positions[i]=curr;
            curr=c.after(curr);

        }
        return positions;


    } 
    
    public Integer[] clusterSizes(){
        Cluster<E> curr=pheader.getNextCluster();
        Integer[] sizes=new Integer[size()];
        for (int i=0; i<size(); i++){
            sizes[i]=curr.size();
            curr=after(curr);

        }
        Arrays.sort(sizes, Collections.reverseOrder());

        return sizes;

    }

    public int numberOfClusters(){
        return size;
    }

    //Utility methods
    public int size(){
        return size;
    }

    public void addLast(Cluster<E> c){
        ptrailer.getPrevCluster().setNextCluster(c);
        ptrailer.setPrevCluster(c);
        size++;

    }

    public Cluster<E> after(Cluster<E> c){
        return c.getNextCluster();

    }

    public Cluster<E> before(Cluster<E> c){
        return c.getPrevCluster();

    }

    public Cluster<E> first() {
        return pheader.getNextCluster();
    }

    public void remove(Cluster<E> c){
        c.getPrevCluster().setNextCluster(c.getNextCluster());
        c.getNextCluster().setPrevCluster(c.getPrevCluster());
        size--;
    }

    //Helper methods
    public Cluster<E> min(Cluster<E> c1, Cluster<E> c2){
        return (c1.size()<=c2.size()? c1:c2);
    }

    public Node<E>[] getLeaders(){
        Node<E>[] leaders=new Node[size()];
        Cluster<E> curr = first();
        for (int i=0; i<size(); i++){
            leaders[i]=curr.first();
            curr=after(curr);
        }
        return leaders;
    }




    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder("Partition\n|\n");
        Cluster<E> curr=this.first();
        while (curr !=ptrailer){
            sb.append(curr.toString());
            curr = this.after(curr);
        if (curr != ptrailer)
            sb.append("\n");
        }
        return sb.toString();
    }

}

class Edge {
  Node<Integer> o;
  Node<Integer> d;
  int weight; 

  Edge(Node<Integer> o, Node<Integer> d, int weight){
        this.o=o;
        this.d=d;
        this.weight=weight; 
  }
}


public class ParisMetro { 

    static class MetroEdge { 
        int v1, v2, w;
        MetroEdge(int a, int b, int c) {v1=a;v2=b;w=c;}
    }

    static class Segment { 
        int a, b, w;
        Segment(int a, int b, int w) { this.a=a;this.b=b;this.w=w;}
    }

    public static void main (String[] args) {
        readMetro();
    }

    public static void readMetro() { 

        System.out.println("\nStart Reading Metro");
        Scanner scan=new Scanner(System.in);

        int n=scan.nextInt(); 
        int m=scan.nextInt(); 
        System.out.println("Paris Metro Graph has "+n+" vertices and "+m+" edges."); 

       
        Map<Integer, String> idname = new HashMap<>(); 
        Set<Integer> vertexIds = new HashSet<>(); 

        Map<Integer, List<MetroEdge>> adj = new HashMap<>(); 
        Set<Integer> walkingVertices = new HashSet<>(); 

        for (int i = 0; i < n; i++) {
            int vertexnum = Integer.valueOf(scan.next()); 
            String stname = scan.nextLine().trim(); 

            idname.put(vertexnum, stname); 
            vertexIds.add(vertexnum); 
            adj.put(vertexnum, new ArrayList<MetroEdge>()); 
        }

        scan.nextLine(); 

        List<MetroEdge> metroEdges = new ArrayList<>(); 

        for (int i = 0; i < m; i++) {
            int v1 = scan.nextInt(); int v2 = scan.nextInt(); int weight = scan.nextInt(); 
            metroEdges.add(new MetroEdge(v1, v2, weight)); 
            List<MetroEdge> list = adj.get(v1);
            if (list == null) {
                list = new ArrayList<>();
                adj.put(v1, list);
            }
            list.add(new MetroEdge(v1, v2, weight)); 
            if (weight == -1) {
                walkingVertices.add(v1);
                walkingVertices.add(v2);
            }
        }

        System.out.println("End Reading Metro\n"); 

       
        Partition<Integer> pt = new Partition<>(); 
        Map<Integer, Node<Integer>> nodeOfVertex = new HashMap<>(); 

        for (Integer vid : vertexIds) {
            Node<Integer> nd = pt.makeCluster(vid); 
            nodeOfVertex.put(vid, nd); 
        }

        for (MetroEdge me : metroEdges) {
            if (me.w == -1) {
                Node<Integer> a = nodeOfVertex.get(me.v1);
                Node<Integer> b = nodeOfVertex.get(me.v2);
                if (a != null && b != null)
                    pt.union(a, b); 
            }
        }

      
        Map<Cluster<Integer>, Integer> clusterToHubId = new HashMap<>(); 
        Map<Integer, Integer> vertexToHubId = new HashMap<>(); 
        Map<Integer, List<Integer>> hubIdToVertices = new HashMap<>();

        int nextHub = 1;
        for (Integer vid : walkingVertices) {
            Node<Integer> nnode = nodeOfVertex.get(vid);
            Node<Integer> leader = pt.find(nnode);
            Cluster<Integer> c = leader.getCluster();
            if (!clusterToHubId.containsKey(c)) {
                clusterToHubId.put(c, nextHub);
                hubIdToVertices.put(nextHub, new ArrayList<>());
                nextHub++;
            }
            int hid = clusterToHubId.get(c);
            vertexToHubId.put(vid, hid);
            hubIdToVertices.get(hid).add(vid);
        }

        int numHubs = nextHub - 1;
        int totalHubVertices = 0;
        for (List<Integer> list : hubIdToVertices.values()) totalHubVertices += list.size();

        String[] hubNames = new String[numHubs + 1]; 
        for (int hid = 1; hid <= numHubs; hid++) {
            List<Integer> list = hubIdToVertices.get(hid);
            if (list != null && list.size() > 0) {
                int representativeVid = list.get(0);
                hubNames[hid] =  idname.get(representativeVid);
            } else {
                hubNames[hid] = "Hub" + hid;
            }
        }

        

        List<Segment> segments = new ArrayList<>(); 

        Set<Integer> hubVertexSet = new HashSet<>(vertexToHubId.keySet()); 

        for (Integer startVid : hubVertexSet) {
            int startHub = vertexToHubId.get(startVid);
            List<MetroEdge> outs = adj.getOrDefault(startVid, new ArrayList<>());
            for (MetroEdge me : outs) {
                if (me.w <= 0) continue; 
                Deque<int[]> stack = new ArrayDeque<>();
                boolean[] visitedSmall = null; 
                stack.push(new int[]{ me.v2, me.w }); 
                Map<Integer, Integer> bestCostTo = new HashMap<>();
                bestCostTo.put(me.v2, me.w);

                while (!stack.isEmpty()) {
                    int[] top = stack.pop();
                    int cur = top[0];
                    int acc = top[1];

                    if (hubVertexSet.contains(cur)) {
                        int endHub = vertexToHubId.get(cur);
                        if (endHub != startHub) {
                            int a = Math.min(startHub, endHub);
                            int b = Math.max(startHub, endHub);
                            segments.add(new Segment(a, b, acc)); 
                        }
                        continue;
                    }

                    List<MetroEdge> nexts = adj.getOrDefault(cur, new ArrayList<>());
                    for (MetroEdge ne : nexts) {
                        if (ne.w <= 0) continue; 
                        int nxt = ne.v2;
                        int newCost = acc + ne.w;
                        Integer prevBest = bestCostTo.get(nxt);
                        if (prevBest == null || newCost < prevBest) {
                            bestCostTo.put(nxt, newCost);
                            stack.push(new int[]{ nxt, newCost });
                        }
                    }
                } 
            } 
        } 
        
        int possibleSegments = segments.size();

        
        System.out.print("Hub Stations = [ "); 
        for (int hid = 1; hid <= numHubs; hid++) {
            System.out.print(hubNames[hid]);
            if (hid < numHubs) System.out.print(", ");
        }
        System.out.println(" ]"); 

        System.out.println("Number of Hub Stations = " + numHubs + " (total Hub Vertices = " + totalHubVertices + ")"); 
        System.out.println("Number of Possible Segments = " + possibleSegments); 

        

        Partition<Integer> hubPart = new Partition<>(); 
        Node<Integer>[] hubNodes = new Node[numHubs + 1]; 
        for (int h = 1; h <= numHubs; h++) {
            hubNodes[h] = hubPart.makeCluster(h);
        }

        List<Segment> segCopy = new ArrayList<>(segments);
        Collections.sort(segCopy, new Comparator<Segment>() { public int compare(Segment a, Segment b) { return a.w - b.w; } }); 

        int totalCost = 0;
        List<Segment> mstEdges = new ArrayList<>();
        int edgesUsed = 0;
        for (Segment s : segCopy) {
            Node<Integer> aNode = hubNodes[s.a];
            Node<Integer> bNode = hubNodes[s.b];
            if (hubPart.find(aNode) != hubPart.find(bNode)) {
                totalCost += s.w;
                hubPart.union(aNode, bNode);
                mstEdges.add(s);
                edgesUsed++;
                if (edgesUsed == numHubs - 1) break;
            }
        }

        boolean ok = true;
        if (numHubs > 0) {
            Node<Integer> first = hubNodes[1];
            int sizeCluster = hubPart.clusterSize(first);
            if (sizeCluster != numHubs) ok = false;
        }

        if (!ok) {
            System.out.println("Impossible"); 
            return;
        }

        System.out.println("Total Cost = $" + totalCost); 
        System.out.println("Segments to Buy:"); 
        int idx = 1;
        for (Segment s : mstEdges) {
            String nameA = hubNames[s.a];
            String nameB = hubNames[s.b];
            System.out.println(idx + "( " + nameA + " - " + nameB + " ) - $" + s.w);
            idx++;
        }

    }
} 
