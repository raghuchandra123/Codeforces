import java.util.*;

public class MemoryCellInterception {


    private static class Node {
        private int simpleLengthByDiff, freq;
        private int sumLnt;

        public Node () {
            simpleLengthByDiff = 0;
            freq = 0;
            sumLnt = 0;
        }

        public void incrementFreq() {
            freq++;
        }

        public Node(int simpleLengthByDiff, int freq) {
            this.simpleLengthByDiff = simpleLengthByDiff;
            this.freq = freq;
            this.sumLnt = simpleLengthByDiff;
        }

        public void setSimpleLengthByDiff(int simpleLengthByDiff) {
            this.simpleLengthByDiff = simpleLengthByDiff;
        }

        public void setFreq(int freq) {
            this.freq = freq;
        }

        public int getSimpleLengthByDiff() {
            return simpleLengthByDiff;
        }

        public int getFreq() {
            return freq;
        }

        public int getSumLnt() {
            return sumLnt;
        }

        public void setSumLnt(int sumLnt) {
            this.sumLnt = sumLnt;
        }

        public int getLen() {
            return freq*simpleLengthByDiff;
        }

        @Override
        public String toString() {
            return "Node{" +
                    "simpleLengthByDiff=" + simpleLengthByDiff +
                    ", freq=" + freq +
                    ", sumLnt=" + sumLnt +
                    '}';
        }
    }

    public static void main(String[] args) {
        int q, n, m;
//        int tmp, preR=0, currentR;
        List<Integer> distinctReads;
        String s, t;
        Scanner sc = new Scanner(System.in);
        q = sc.nextInt();
//        tmp = q;

        while (q-- != 0) {
            n  = sc.nextInt();
            m = sc.nextInt();
            sc.nextLine();
            s = sc.nextLine();
            t = sc.nextLine();

//            if (tmp == 10000) {
//                currentR = preR + calculateR(s) + calculateR(t);
//                if (preR < 425 && 425 <= currentR) {
//                    System.out.println(s);
//                    System.out.println(t);
//                }
//                preR = currentR;
//                continue;
//            }

            distinctReads = determineDistinctReads(s,t);
            printTheList(distinctReads);
            distinctReads = determineDistinctReads(t,s);
            printTheList(distinctReads);
        }
    }

    private static int calculateR(String s) {
        int rs=0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == 'R') {
                rs++;
            }
        }
        return rs;
    }

    private static void printTheList(List<Integer> lst) {
        for (Integer v : lst) {
            System.out.print(v+" ");
        }
        System.out.println();
    }

    private static List<Integer> determineDistinctReads(String s, String t) {

        int i, lastWriteIndex = -1;
        int lastW = -1;
        boolean writeExists = false;
        List<Node> simpleLengthAndFreqList = new ArrayList<>();
        Map<Integer, Node> simpleLengthToNodeMap = new HashMap<>();
        List<Integer> totalDistinct = new ArrayList<>();
        int td=0;

        for (i = 0; i < t.length(); i++) {
            if (t.charAt(i) == 'W') {
                writeExists = true;
                lastW = i;
                if (lastWriteIndex == -1) {
                    lastWriteIndex = i;
                }
                else {
                    if (simpleLengthToNodeMap.containsKey(i - lastWriteIndex)) {
                        Node getSimpleLengthNode = simpleLengthToNodeMap.get(i - lastWriteIndex);
                        getSimpleLengthNode.incrementFreq();
                        lastWriteIndex = i;
                    }
                    else {
                        Node newSimpleLength = new Node(i-lastWriteIndex, 1);
                        simpleLengthAndFreqList.add(newSimpleLength);
                        simpleLengthToNodeMap.put(i-lastWriteIndex, newSimpleLength);
                        lastWriteIndex = i;
                    }
                }
            }
        }
        Collections.sort(simpleLengthAndFreqList, (x,y) -> {
            return x.getSimpleLengthByDiff() - y.getSimpleLengthByDiff();
        });

        int prev = 0, totalFreq = 0, index = 0, cumulatedFreq = 0, rightFreq;
        for (i = 0; i < simpleLengthAndFreqList.size(); i++) {
            simpleLengthAndFreqList.get(i).setSumLnt(prev + (simpleLengthAndFreqList.get(i).getLen()));
            prev = prev + (simpleLengthAndFreqList.get(i).getLen());
            totalFreq += simpleLengthAndFreqList.get(i).getFreq();
        }

//        System.out.println(simpleLengthAndFreqList);

        for (i = 0; (i < s.length()) && (s.charAt(i) == 'R'); i++) {
            while (index < simpleLengthAndFreqList.size() && simpleLengthAndFreqList.get(index).getSimpleLengthByDiff() <= i) {
                cumulatedFreq += simpleLengthAndFreqList.get(index).getFreq();
                index++;
            }
//            System.out.println("INdex : "+index);

            rightFreq = totalFreq - cumulatedFreq;
//            System.out.println("Right freq: "+rightFreq);
            td += (rightFreq*(i+1));
            if (index > 0) {
                td += (simpleLengthAndFreqList.get(index-1).getSumLnt());
            }
            if (writeExists) {
                td += (i+1);
            }
            td++;
            totalDistinct.add(td);
            td=0;
        }

        for (; i < s.length(); i++) {
            if (s.charAt(i) == 'W') {
                lastWriteIndex = i;
            }
            else {
                if (writeExists) {
                    totalDistinct.add(Math.max(t.length() + 1, lastW+1+i - lastWriteIndex));
                }
                else {
                    totalDistinct.add(t.length() + 1);
                }
            }
        }
        return totalDistinct;
    }

}
