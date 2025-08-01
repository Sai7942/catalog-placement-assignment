import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import org.json.JSONObject;

public class Polynomial {
    static class Point {
        int x;
        BigInteger y;

        Point(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws IOException {
        String inputFile = "input2.json";
        String jsonString = Files.readString(Paths.get(inputFile));
        JSONObject json = new JSONObject(jsonString);

        JSONObject keysObj = json.getJSONObject("keys");
        int n = keysObj.getInt("n");
        int k = keysObj.getInt("k");
        BigInteger modulus = null;

        if (keysObj.has("modulus")) {
            modulus = new BigInteger(keysObj.getString("modulus"));
        } else {
            System.err.println("[Warning] No modulus provided; using standard arithmetic.");
        }

        List<Point> points = new ArrayList<>();
        for (String key : json.keySet()) {
            if (key.equals("keys"))
                continue;
            try {
                int x = Integer.parseInt(key);
                JSONObject entry = json.getJSONObject(key);
                int base = Integer.parseInt(entry.getString("base"));
                String value = entry.getString("value");
                BigInteger y = new BigInteger(value, base);
                points.add(new Point(x, y));
            } catch (Exception e) {
                /* skip non-integer keys */ }
        }

        if (points.size() < k) {
            System.err.println("Not enough valid points to reconstruct the polynomial.");
            return;
        }
        points.sort(Comparator.comparingInt(p -> p.x));
        List<Point> selectedPoints = points.subList(0, k);

        BigInteger constantTerm;
        if (modulus != null)
            constantTerm = lagrangeInterpolationAtZeroMod(selectedPoints, modulus);
        else
            constantTerm = lagrangeInterpolationAtZero(selectedPoints);

        System.out.println("P(0) = " + constantTerm);
    }

    static BigInteger lagrangeInterpolationAtZero(List<Point> points) {
        BigInteger result = BigInteger.ZERO;
        int size = points.size();
        for (int i = 0; i < size; i++) {
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            int xi = points.get(i).x;
            for (int j = 0; j < size; j++) {
                if (i == j)
                    continue;
                int xj = points.get(j).x;
                numerator = numerator.multiply(BigInteger.valueOf(-xj));
                denominator = denominator.multiply(BigInteger.valueOf(xi - xj));
            }
            BigInteger li = numerator.divide(denominator);
            result = result.add(points.get(i).y.multiply(li));
        }
        return result;
    }

    // Lagrange interpolation at x=0, with all arithmetic mod p modulus required
    // because shamirs secret code is mentioned
    static BigInteger lagrangeInterpolationAtZeroMod(List<Point> points, BigInteger modulus) {
        BigInteger result = BigInteger.ZERO;
        int size = points.size();
        for (int i = 0; i < size; i++) {
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            int xi = points.get(i).x;
            for (int j = 0; j < size; j++) {
                if (i == j)
                    continue;
                int xj = points.get(j).x;
                numerator = numerator.multiply(BigInteger.valueOf(-xj)).mod(modulus);
                denominator = denominator.multiply(BigInteger.valueOf(xi - xj)).mod(modulus);
            }
            // Modular required because of Shamir's secret code is mentioned
            BigInteger denomInv = denominator.modInverse(modulus);
            BigInteger li = numerator.multiply(denomInv).mod(modulus);
            result = result.add(points.get(i).y.multiply(li)).mod(modulus);
        }
        return result;
    }
}
