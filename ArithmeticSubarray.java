
import java.util.*;

public class ArithmeticSubarray {

    private static class DoubleNode {

        int freeLeft, freeRight, restricted;

        public DoubleNode(int freeLeft, int freeRight, int restricted) {
            this.freeLeft = freeLeft;
            this.freeRight = freeRight;
            this.restricted = restricted;
        }

        public DoubleNode() {
        }

        public int getFreeLeft() {
            return freeLeft;
        }

        public void setFreeLeft(int freeLeft) {
            this.freeLeft = freeLeft;
        }

        public int getFreeRight() {
            return freeRight;
        }

        public void setFreeRight(int freeRight) {
            this.freeRight = freeRight;
        }

        public int getRestricted() {
            return restricted;
        }

        public void setRestricted(int restricted) {
            this.restricted = restricted;
        }
    }

    private static class LinkedNode {
        int sum, freeElements;
        LinkedList<DoubleNode> listOfFreeElements;

        public LinkedNode(int sum, int freeElements, LinkedList<DoubleNode> listOfFreeElements) {
            this.sum = sum;
            this.freeElements = freeElements;
            this.listOfFreeElements = listOfFreeElements;
        }

        public LinkedNode() {
        }

        public int getSum() {
            return sum;
        }

        public void setSum(int sum) {
            this.sum = sum;
        }

        public int getFreeElements() {
            return freeElements;
        }

        public void setFreeElements(int freeElements) {
            this.freeElements = freeElements;
        }

        public LinkedList<DoubleNode> getListOfFreeElements() {
            return listOfFreeElements;
        }

        public void setListOfFreeElements(LinkedList<DoubleNode> listOfFreeElements) {
            this.listOfFreeElements = listOfFreeElements;
        }
    }

    private static void updateLinkedList(LinkedNode linkedNode, int k) {
        LinkedList<DoubleNode> listOfFreeElements = linkedNode.getListOfFreeElements();
        int sumOfRestricted = linkedNode.getSum();
        int totalFreeElements = linkedNode.getFreeElements();
        Iterator<DoubleNode> lastIt = listOfFreeElements.descendingIterator();

        while (sumOfRestricted > k) {
            DoubleNode lastDoubleNode = lastIt.next();
            sumOfRestricted  = sumOfRestricted - lastDoubleNode.getRestricted();
            totalFreeElements = totalFreeElements - lastDoubleNode.getFreeRight();
            lastIt.remove();
        }

        linkedNode.setSum(sumOfRestricted);
        linkedNode.setFreeElements(totalFreeElements);
    }

    public static void main(String[] args) {
        int t, n, k, restricted, arithmeticDiff;
        Scanner sc = new Scanner(System.in);
        t = sc.nextInt();
        while (t-- != 0) {
            n = sc.nextInt();
            k = sc.nextInt();
            sc.nextLine();

            int[] a = Arrays.stream(sc.nextLine().split(" ")).mapToInt(Integer::parseInt).toArray();
            Map<Integer, LinkedNode>[] dp = new HashMap[n];

            for (int i = 0; i < n; i++) {
                dp[i] = new HashMap<>();
            }
            int maxFreeElements = 1;

            for (int i=0; i < a.length; i++) {
                for (int j = i-1; j >= 0 && j >= (i-k-1); j--) {
                    restricted = i-j-1;
                    if ((Math.abs(a[i]-a[j])%(restricted+1)) == 0) {
                        arithmeticDiff = (a[i]-a[j])/(restricted+1);
                        if (!dp[i].containsKey(arithmeticDiff)) {
                            if (dp[j].containsKey(arithmeticDiff)) {
                                LinkedNode linkedNode = dp[j].get(arithmeticDiff);
                                if (restricted == 0) {
                                    LinkedList<DoubleNode> doubleNodeLinkedList = linkedNode.getListOfFreeElements();
                                    DoubleNode firstDoubleNode = doubleNodeLinkedList.get(0);
                                    if (doubleNodeLinkedList.size() == 1 && firstDoubleNode.getRestricted() == 0) {
                                        firstDoubleNode.setFreeRight(firstDoubleNode.getFreeRight() + 1);
                                    }
                                    else {
                                        firstDoubleNode.setFreeLeft(firstDoubleNode.getFreeLeft() + 1);
                                    }
                                    linkedNode.setFreeElements(linkedNode.getFreeElements() + 1);
                                    if (maxFreeElements < linkedNode.getFreeElements()) {
                                        maxFreeElements = linkedNode.getFreeElements();
                                    }
                                }
                                else {
                                    LinkedList<DoubleNode> doubleNodeLinkedList = linkedNode.getListOfFreeElements();
                                    DoubleNode firstDoubleNode = doubleNodeLinkedList.get(0);
                                    if (doubleNodeLinkedList.size() == 1 && firstDoubleNode.getRestricted() == 0) {
                                        firstDoubleNode.setFreeLeft(1);
                                        firstDoubleNode.setRestricted(restricted);
                                        linkedNode.setFreeElements(linkedNode.getFreeElements() + 1);
                                        linkedNode.setSum(restricted);
                                    }
                                    else {
                                        DoubleNode newFirstDoubleNode = new DoubleNode(1, firstDoubleNode.getFreeLeft(), restricted);
                                        doubleNodeLinkedList.addFirst(newFirstDoubleNode);
                                        linkedNode.setFreeElements(linkedNode.getFreeElements() + 1);
                                        linkedNode.setSum(linkedNode.getSum() + restricted);
                                        updateLinkedList(linkedNode, k);
                                    }
                                    if (maxFreeElements < linkedNode.getFreeElements()) {
                                        maxFreeElements = linkedNode.getFreeElements();
                                    }
                                }
                                dp[i].put(arithmeticDiff, linkedNode);
                                dp[j].remove(arithmeticDiff);
                            }
                            else {
                                if (restricted == 0) {
                                    DoubleNode newFirstDoubleNode = new DoubleNode(0, 2, restricted);
                                    LinkedList<DoubleNode> doubleNodeLinkedList = new LinkedList<>();
                                    doubleNodeLinkedList.addFirst(newFirstDoubleNode);
                                    LinkedNode linkedNode = new LinkedNode(0, 2, doubleNodeLinkedList);
                                    dp[i].put(arithmeticDiff, linkedNode);
                                    if (maxFreeElements < 2) {
                                        maxFreeElements = 2;
                                    }

                                }
                                else {
                                    DoubleNode newFirstDoubleNode = new DoubleNode(1, 1, restricted);
                                    LinkedList<DoubleNode> doubleNodeLinkedList = new LinkedList<>();
                                    doubleNodeLinkedList.addFirst(newFirstDoubleNode);
                                    LinkedNode linkedNode = new LinkedNode(restricted, 2, doubleNodeLinkedList);
                                    dp[i].put(arithmeticDiff, linkedNode);
                                    if (maxFreeElements < 2) {
                                        maxFreeElements = 2;
                                    }
                                }
                            }
                        }
                    }
                }
                if ((i-(k+1)) > -1) {
                    dp[i-(k+1)].clear();
                }
            }

            if ((maxFreeElements + k) > n) {
                System.out.println(n);
            }
            else {
                System.out.println(maxFreeElements+k);
            }
        }
    }

}
