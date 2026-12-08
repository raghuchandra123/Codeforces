import java.util.*;


public class CirnoAndTheMathProblem {

    private static int[] primes;

    public static void main(String[] args) {
        int t, n, m;
        primes = new int[]{2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 53, 59, 61, 67, 71, 73, 79, 83, 89, 97,
                101, 103, 107, 109, 113, 127, 131, 137, 139, 149, 151, 157, 163, 167, 173, 179, 181, 191, 193, 197, 199, 211, 223};
        Scanner sc = new Scanner(System.in);
        t = sc.nextInt();
        n = 50000;
        m = 50000;

        Map<Integer, long[]> map = new HashMap<>();
        int rows = n/64;
        int bitIndex = 64;
        if (n%64 != 0) {
            bitIndex = n%64;
            rows++;
        }
        long[] xors = new long[rows+1];
        long[][] dp = new long[rows+1][m+1];
        for (int j = 1; j <= m; j++) {
            int[] primeProducts = generatePrimeProducts(j);
            long[] excludeXor = exclude( primeProducts, map, rows);
            leftShift(xor(excludeXor, xors), dp, j);
            updateMap(map, dp, j, primeProducts);
            updateXors(dp, j, xors);
        }

        while (t-- != 0) {
            n = sc.nextInt();
            m = sc.nextInt();

            bitIndex = 64;
            rows = n/64;
            if (n%64 != 0) {
                bitIndex = n%64;
                rows++;
            }
            int ans = 0;
            for (int i = 1; i <= m; i++) {
                if (getBit(dp[rows][i], bitIndex) == 1) {
                    ans = ans ^ 1;
                }
            }
            System.out.println(ans);
        }


    }

    private static void updateXors(long[][] dp, int j, long[] xors) {
        int rows = dp.length - 1;
        for (int i = 1; i <= rows; i++) {
            xors[i] = xors[i] ^ dp[i][j];
        }
    }

    private static void updateMap(Map<Integer,long[]> map, long[][] dp, int j, int[] primeProducts) {
        long[] newLengths;
        int rows = dp.length  - 1;
        for (int p : primeProducts) {
            if (map.containsKey(p)) {
                newLengths = map.get(p);
            }
            else {
                newLengths = new long[dp.length];
                map.put(p, newLengths);
            }
            for (int i = 1; i <= rows; i++) {
                newLengths[i] = newLengths[i] ^ dp[i][j];
            }
        }
    }

    private static long getBit(long l, int bitIndex) {
        while (bitIndex != 1) {
            bitIndex--;
            l = l >> 1;
        }
        return (l & 1);
    }

    private static void leftShift(long[] result, long[][] dp, int j) {
        int rows = dp.length - 1;
        for (int i = rows; i > 0; i--) {
            dp[i][j] = (result[i] << 1);
            if (result[i-1] < 0) {
                dp[i][j] = (dp[i][j] | 1);
            }
        }
        dp[1][j] = (dp[1][j] | 1);
    }

    private static long[] xor(long[] excludeXor, long[] xors) {
        int rows = excludeXor.length - 1;
        for (int i = 1; i <= rows; i++) {
            excludeXor[i] = excludeXor[i]^xors[i];
        }
        return excludeXor;
    }

    private static long[] exclude(int[] primeProducts, Map<Integer,long[]> map, int rows) {
        long[] sum = new long[rows+1];
        for (int p : primeProducts) {
            if (map.containsKey(p)) {
                xor(sum, map.get(p));
            }
        }
        return sum;
    }

    private static int[] generatePrimeProducts(int n) {

        List<Integer> primeProducts = new ArrayList<>();

        for (int p : primes) {
            if (p*p > n) {
                if (n > 1) {
                    primeProducts.add(n);
                }
                break;
            }
            boolean isDiv = false;
            while (n%p == 0) {
                isDiv = true;
                n  = n/p;
            }

            if (isDiv) {
                primeProducts.add(p);
            }
        }

        int perm = 1 << primeProducts.size();
        int[] allPrimeProducts = new int[perm-1];
        int index = 0;
        for (int i = 1; i < perm; i++) {
            allPrimeProducts[index++] = generateProduct(i, primeProducts);
        }
        return allPrimeProducts;
    }

    private static int generateProduct(int num, List<Integer> primeProducts) {
        int index = 0;
        int product = 1;
        while (num != 0) {
            if ((num&1) != 0) {
                product = product*(primeProducts.get(index));
            }
            num = num>>1;
            index++;
        }
        return product;
    }

}
