import java.util.Arrays;
import java.util.Scanner;

public class CleanSubstrings {


    private static class SegmentTree {

        int n;
        int[] tree;

        public SegmentTree(String s) {
            n = s.length();
            tree = new int[2*n + 64];

            for (int index = 0; index < s.length(); index++) {
                tree[index] = s.charAt(index) - '0';
            }

            treePefy(tree, 0, n-1);
        }

        private void treePefy(int[] tree, int start, int end) {
            if (start == end) {
                return;
            }

            int next = end, i = start;
            while (i <= end) {
                tree[++next] = tree[i];
                if ((i+1) <= end) {
                    i++;
                    tree[next] += tree[i++];
                }
                else {
                    break;
                }
            }
            treePefy(tree, end+1, next);
        }

        public int getBit(int index) {
            return tree[index];
        }

        public boolean flip(int index) {
            tree[index] = (tree[index] == 1)?0:1;
            correctTree(0, n-1, index);
            if (index > 0 && index < (n-1)) {
                if (tree[index-1] == tree[index+1] && tree[index] != tree[index+1]) {
                    return true;
                }
            }
            return false;
        }

        private void correctTree(int start, int end, int index) {
            if (start == end) {
                return;
            }

            int parent = (index - start)/2;
            int child1 = parent*2 + start, child2 = child1+1;

            parent += end+1;

            tree[parent] = tree[child1];
            if (child2 <= end) {
                tree[parent] += tree[child2];
            }

            int newStart = end+1, newEnd = newStart + ((end - start)/2);
            correctTree(newStart, newEnd, parent);
        }

        public int getOnesCount(int start , int end) {
            return getOnes(start, end, 0, n-1,tree[start],tree[end]);
        }

        public int getZerosCount(int start, int end) {
            return end - start + 1 - getOnes(start, end, 0, n-1,tree[start],tree[end]);
        }

        private int getOnes(int rangeBeg, int rangeEnd, int start, int end, int leftSum, int rightSum) {
            if (rangeBeg == rangeEnd) {
                return leftSum;
            }

            int beginningParent = (rangeBeg-start)/2 + end +1, endingParent = (rangeEnd-start)/2 + end +1;
            int newStart = end+1, newEnd = (end - start)/2 + newStart;

            if (beginningParent ==  endingParent) {
                return getOnes(beginningParent, endingParent, newStart, newEnd, leftSum+rightSum, leftSum+rightSum);
            }
            if ((rangeBeg-start)%2 == 0) {
                leftSum += tree[beginningParent] - tree[rangeBeg];
            }

            if ((rangeEnd - start)%2 == 1) {
                rightSum += tree[endingParent] - tree[rangeEnd];
            }

            return getOnes( beginningParent, endingParent, newStart, newEnd, leftSum, rightSum);
        }

        public boolean allSame(int flipInex) {
            if (flipInex > 0 && flipInex < (n-1) && tree[flipInex] == tree[flipInex-1] && tree[flipInex-1] == tree[flipInex+1]) {
                return true;
            }
            return false;
        }

        public boolean rightAligned(int flipInex) {
            if (flipInex > 0 && flipInex < (n-1) && tree[flipInex] == tree[flipInex+1] && tree[flipInex-1] != tree[flipInex+1]) {
                return true;
            }
            return false;
        }

        public boolean leftAligned(int flipInex) {
            if (flipInex > 0 && flipInex < (n-1) && tree[flipInex] == tree[flipInex-1] && tree[flipInex-1] != tree[flipInex+1]) {
                return true;
            }
            return false;
        }
    }



    public static void main(String[] args) {
        int t, n, q, flipInex;
        boolean areSame, areAllSame, areDifferentRightAligned, areDifferentLeftAligned;
        Scanner sc = new Scanner(System.in);
        t = sc.nextInt();
        while (t-- != 0) {
            n = sc.nextInt();
            q = sc.nextInt();

            sc.nextLine();
            String s = sc.nextLine();
            char upcomingChar, currentChar;
            int length = 0, endStringLength;
            long lst1=0, lst2=0, totalMinFlips=0 , toSwap;
            for (int i = s.length() - 1; i > -1; i--) {
                currentChar = s.charAt(i);
                if (i > 0) {
                    upcomingChar = s.charAt(i-1);
                }
                else {
                    upcomingChar = '2';
                }

                if (upcomingChar == currentChar) {
                    length++;
                }
                else {
                    length++;
                    endStringLength = n - i;

                    endStringLength = endStringLength - length;
                    lst2 = lst2 + endStringLength;

                    totalMinFlips = totalMinFlips + lst2*length;

                    toSwap = lst2;
                    lst2 = lst1;
                    lst1 = toSwap;

                    length = 0;
                }
            }
            long[] ans = new long[q+1];
            int index = 0;

            ans[index++] = (totalMinFlips);

            SegmentTree tree = new SegmentTree(s);

            while (q-- != 0) {
                flipInex = sc.nextInt();
                if (n == 1) {
                    ans[index++] = 0;
                    continue;
                }
                flipInex--;

                areSame = tree.flip(flipInex);
                areAllSame =  tree.allSame(flipInex);
                areDifferentRightAligned = tree.rightAligned(flipInex);
                areDifferentLeftAligned = tree.leftAligned(flipInex);
                if (areSame) {
                    if (tree.getBit(flipInex) == 0) {
                        totalMinFlips += (long)flipInex*(n-flipInex) - (long)tree.getZerosCount(0,flipInex-1) + tree.getOnesCount(flipInex+1, n-1);
                        ans[index++] = totalMinFlips;
                    }
                    else {
                        totalMinFlips += (long)flipInex*(n-flipInex) - (long)tree.getOnesCount(0,flipInex-1) + tree.getZerosCount(flipInex+1, n-1);
                        ans[index++] = totalMinFlips;
                    }
                }
                else if (areAllSame) {
                    if (tree.getBit(flipInex) == 0) {
                        totalMinFlips -= ((long)flipInex*(n-flipInex) - (long)tree.getOnesCount(0,flipInex-1) + tree.getZerosCount(flipInex+1, n-1));
                        ans[index++] = totalMinFlips;
                    }
                    else {
                        totalMinFlips -= ((long)flipInex*(n-flipInex) - (long)tree.getZerosCount(0,flipInex-1) + tree.getOnesCount(flipInex+1, n-1));
                        ans[index++] = totalMinFlips;
                    }
                }
                else if (areDifferentRightAligned) {
                    if (tree.getBit(flipInex) == 0) {
                        totalMinFlips += ((long)tree.getOnesCount(0, flipInex-1) - (long)tree.getZerosCount(flipInex+1, n-1));
                        ans[index++] = totalMinFlips;
                    }
                    else {
                        totalMinFlips += ((long)tree.getZerosCount(0, flipInex-1) - (long)tree.getOnesCount(flipInex+1, n-1));
                        ans[index++] = totalMinFlips;
                    }
                }
                else if (areDifferentLeftAligned) {
                    if (tree.getBit(flipInex) == 0) {
                        totalMinFlips += ((long)tree.getOnesCount(flipInex+1, n-1) - (long)tree.getZerosCount(0, flipInex-1));
                        ans[index++] = totalMinFlips;
                    }
                    else {
                        totalMinFlips += ((long)tree.getZerosCount(flipInex+1, n-1) - (long)tree.getOnesCount(0, flipInex-1));
                        ans[index++] = totalMinFlips;
                    }
                }
                else if ( flipInex > 0) {
                    if (tree.getBit(flipInex) == tree.getBit(flipInex-1)) {
                        if (tree.getBit(flipInex-1) == 0) {
                            totalMinFlips = totalMinFlips - tree.getZerosCount(0, n-2);
                            ans[index++] = totalMinFlips;
                        }
                        else {
                            totalMinFlips = totalMinFlips - tree.getOnesCount(0, n-2);
                            ans[index++] = totalMinFlips;
                        }
                    }
                    else {
                        if (tree.getBit(flipInex-1) == 0) {
                            totalMinFlips = totalMinFlips + tree.getZerosCount(0, n-2);
                            ans[index++] = totalMinFlips;
                        }
                        else {
                            totalMinFlips = totalMinFlips + tree.getOnesCount(0, n-2);
                            ans[index++] = totalMinFlips;
                        }
                    }
                }
                else {
                    if (tree.getBit(flipInex) == tree.getBit(flipInex+1)) {
                        if (tree.getBit(flipInex+1) == 0) {
                            totalMinFlips = totalMinFlips - tree.getZerosCount(1, n-1);
                            ans[index++] = totalMinFlips;
                        }
                        else {
                            totalMinFlips = totalMinFlips - tree.getOnesCount(1, n-1);
                            ans[index++] = totalMinFlips;
                        }
                    }
                    else {
                        if (tree.getBit(flipInex + 1) == 0) {
                            totalMinFlips = totalMinFlips + tree.getZerosCount(1, n-1);
                            ans[index++] = totalMinFlips;
                        }
                        else {
                            totalMinFlips = totalMinFlips + tree.getOnesCount(1, n-1);
                            ans[index++] = totalMinFlips;
                        }
                    }
                }
            }
            for (int i = 0; i < ans.length; i++) {
                System.out.print(ans[i]+" ");
            }
            System.out.println();
        }
    }

}
