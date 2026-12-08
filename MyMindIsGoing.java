import java.util.*;

public class MyMindIsGoing {

    private static Scanner sc;

    public static void main(String[] args) {
        int t, u, v, n, m, tmp, parent, l, r, index;
        sc = new Scanner(System.in);
        int firstNonBipartiteIndex, firstNonBipartiteIndex1Val, firstNonBipartiteIndex2Val, firstNonBipartiteIndex3Val;
        t = sc.nextInt();
        while (t-- != 0) {
            n = sc.nextInt();
            m = sc.nextInt();
            sc.nextLine();

            List<Integer>[] adj = new ArrayList[n];

            for (int i=0; i < n; i++) {
                adj[i] = new ArrayList<>();
            }

            for (int i = 0; i < m; i++) {
                String[] vert = sc.nextLine().split(" ");
                u = Integer.parseInt(vert[0]);
                v = Integer.parseInt(vert[1]);
                u--;v--;
                adj[u].add(v);
                adj[v].add(u);
            }

            int[] numbers = new int[n];
            index = 0;
            boolean[] reached = new boolean[n], reached1;
            for (int i = 0; i < n; i++) {
                if (!reached[i]) {
                    index = bfs(reached, numbers, index, i, adj);
//                    System.out.println("Index : "+index);
                }
            }
//            System.out.println("reached");

            firstNonBipartiteIndex = findIndexOfLastNonBipartite(numbers, 0);
            firstNonBipartiteIndex1Val = numbers[firstNonBipartiteIndex];
            index = 0;
            reached = new boolean[n];
            index = bfs(reached, numbers, index, firstNonBipartiteIndex1Val, adj);
            reached1 = reached.clone();
            l = index;
            for (int i = 0; i < n; i++) {
                if (!reached[i]) {
                    index = bfs(reached, numbers, index, i, adj);
                }
            }

            firstNonBipartiteIndex = findIndexOfLastNonBipartite(numbers, l);
            firstNonBipartiteIndex2Val = numbers[firstNonBipartiteIndex];
            numbers[firstNonBipartiteIndex] = numbers[l];
            numbers[l] = firstNonBipartiteIndex2Val;

            System.out.println("? 2 " + (numbers[0]+1)+" "+(numbers[l]+1));
            System.out.flush();
            int bipartite = sc.nextInt();
            sc.nextLine();
            if (bipartite == 1) {
                System.out.println("! "+(numbers[0]+1)+" "+(numbers[l]+1));
                System.out.flush();
                continue;
            }
            reached = reached1;
            index = l;
            index = bfs(reached, numbers, index, firstNonBipartiteIndex2Val, adj);
            for (int i = 0; i < n; i++) {
                if (!reached[i]) {
                    index = bfs(reached, numbers, index, i, adj);
                }
            }

            if (l < (n-l)) {
                swap(numbers, l);
                l = n-l;
            }
            firstNonBipartiteIndex = findIndexOfLastNonBipartite(numbers, l);
            System.out.println("! "+(numbers[0]+1)+" "+(numbers[firstNonBipartiteIndex]+1));
            System.out.flush();
        }
    }

    private static int bfs(boolean[] reached, int[] numbers, int index, int start, List<Integer>[] adj) {
        Queue<Integer> q = new LinkedList<>();
//        System.out.println("Start : "+start);
        if (!reached[start]) {
            q.add(start);
            reached[start] = true;
        }
        int top;
        while (!q.isEmpty()) {
//            System.out.println(q.peek());
            numbers[index++] = q.peek();
            top = q.poll();
            for (Integer ver : adj[top]) {
                if (!reached[ver]) {
                    q.add(ver);
                    reached[ver] = true;
                }
            }
        }
        return index;
    }

    private static void swap(int[] numbers, int l) {
        int n = numbers.length, last = n-l, tmp;
        for (int i = 0; i < l; i++) {
            tmp = numbers[last];
            numbers[last] = numbers[i];
            numbers[i] = tmp;
            last++;
        }
        tmp = numbers[0];
        numbers[0] = numbers[l];
        numbers[l] = tmp;
    }

    private static int findIndexOfLastNonBipartite(int[] numbers, int l) {
        int r = numbers.length - 1, mid;
        int bipartite;
        while (l < r) {
            mid = (l+r)/2;
            System.out.print("? 1 "+(mid+1));
            for (int i = 0; i <= mid; i++) {
                System.out.print(" "+(numbers[i]+1));
            }
            System.out.println();
            System.out.flush();
            bipartite = sc.nextInt();
            sc.nextLine();

            if (bipartite == 1) {
                l = mid+1;
            }
            else {
                r = mid;
            }
        }
        return r;
    }

}
